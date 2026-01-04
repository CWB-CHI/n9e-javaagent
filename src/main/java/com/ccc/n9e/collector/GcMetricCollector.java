package com.ccc.n9e.collector;

import java.lang.management.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Agent专用GC数据采集工具类（Java 8+兼容）
 */
public class GcMetricCollector {
    // ===================== 累计值存储（计算增量用） =====================
    private static final AtomicLong LAST_YGC_COUNT = new AtomicLong(0);
    private static final AtomicLong LAST_YGC_TIME = new AtomicLong(0);
    private static final AtomicLong LAST_FGC_COUNT = new AtomicLong(0);
    private static final AtomicLong LAST_FGC_TIME = new AtomicLong(0);

    // ===================== GC收集器名称匹配（区分YGC/FGC） =====================
    // 年轻代GC收集器名称关键词
    private static final Set<String> YOUNG_GC_NAMES = new HashSet<String>() {{
        add("ParNew");        // ParNew
        add("DefNew");        // Serial Young
        add("G1 Young");      // G1年轻代
        add("PS Scavenge");   // Parallel Scavenge
    }};
    // 老年代/Full GC收集器名称关键词
    private static final Set<String> OLD_GC_NAMES = new HashSet<String>() {{
        add("ConcurrentMarkSweep"); // CMS
        add("G1 Old");              // G1老年代
        add("PS MarkSweep");        // Parallel Old
        add("Serial Old");          // Serial Old
    }};

    /**
     * 采集GC核心指标（增量+累计）
     *
     * @return GC指标Map，包含所有关键字段
     */
    public static Map<String, Object> collect() {
        Map<String, Object> gcMetrics = new HashMap<>();

        // 1. 采集GC次数/耗时（区分YGC/FGC）
        collectGcCountAndTime(gcMetrics);
        // 2. 采集内存池使用情况（Eden/Survivor/老年代）
        collectMemoryPoolMetrics(gcMetrics);
        // 3. 采集堆/非堆整体内存
        collectHeapMemoryMetrics(gcMetrics);

        return gcMetrics;
    }

    // ===================== 核心方法1：采集GC次数与耗时 =====================
    private static void collectGcCountAndTime(Map<String, Object> metrics) {
        List<GarbageCollectorMXBean> gcBeans = ManagementFactory.getGarbageCollectorMXBeans();
        long ygcCount = 0, ygcTime = 0;
        long fgcCount = 0, fgcTime = 0;

        // 遍历所有GC收集器，累加YGC/FGC的次数和耗时
        for (GarbageCollectorMXBean gcBean : gcBeans) {
            String gcName = gcBean.getName();
            long count = gcBean.getCollectionCount();
            long time = gcBean.getCollectionTime();

            // 过滤无效值（某些JVM返回-1）
            if (count < 0) count = 0;
            if (time < 0) time = 0;

            // 区分YGC/FGC
            if (isYoungGc(gcName)) {
                ygcCount += count;
                ygcTime += time;
            } else if (isOldGc(gcName)) {
                fgcCount += count;
                fgcTime += time;
            }
        }

        // 计算增量（当前累计值 - 上一次累计值）
        long ygcCountDelta = ygcCount - LAST_YGC_COUNT.getAndSet(ygcCount);
        long ygcTimeDelta = ygcTime - LAST_YGC_TIME.getAndSet(ygcTime);
        long fgcCountDelta = fgcCount - LAST_FGC_COUNT.getAndSet(fgcCount);
        long fgcTimeDelta = fgcTime - LAST_FGC_TIME.getAndSet(fgcTime);

        // 存入指标（累计值+增量值）
        metrics.put("ygc.count", ygcCount);
        metrics.put("ygc.count.delta", Math.max(0, ygcCountDelta)); // 避免负数（JVM重置场景）
        metrics.put("ygc.time.ms", ygcTime);
        metrics.put("ygc.time.ms.delta", Math.max(0, ygcTimeDelta));

        metrics.put("fgc.count", fgcCount);
        metrics.put("fgc.count.delta", Math.max(0, fgcCountDelta));
        metrics.put("fgc.time.ms", fgcTime);
        metrics.put("fgc.time.ms.delta", Math.max(0, fgcTimeDelta));
    }

    // ===================== 核心方法2：采集内存池使用（Eden/Survivor/老年代） =====================
    private static void collectMemoryPoolMetrics(Map<String, Object> metrics) {
        List<MemoryPoolMXBean> poolBeans = ManagementFactory.getMemoryPoolMXBeans();
        long edenUsed = 0, edenMax = 0;
        long survivorUsed = 0, survivorMax = 0;
        long oldGenUsed = 0, oldGenMax = 0;

        for (MemoryPoolMXBean poolBean : poolBeans) {
            String poolName = poolBean.getName();
            MemoryUsage usage = poolBean.getUsage();
            if (usage == null) continue;

            // 提取内存值（字节转MB，方便监控）
            long used = usage.getUsed() / 1024 / 1024;
            long max = usage.getMax() < 0 ? 0 : usage.getMax() / 1024 / 1024; // 避免-1（无上限）

            // 区分内存池类型
            if (poolName.contains("Eden")) { // Eden区
                edenUsed += used;
                edenMax += max;
            } else if (poolName.contains("Survivor") || poolName.contains("S0") || poolName.contains("S1")) { // Survivor区
                survivorUsed += used;
                survivorMax += max;
            } else if (poolName.contains("Old") || poolName.contains("Tenured")) { // 老年代
                oldGenUsed += used;
                oldGenMax += max;
            }
        }

        // 存入指标（单位：MB）
        metrics.put("eden.used.mb", edenUsed);
        metrics.put("eden.max.mb", edenMax);
        metrics.put("survivor.used.mb", survivorUsed);
        metrics.put("survivor.max.mb", survivorMax);
        metrics.put("oldgen.used.mb", oldGenUsed);
        metrics.put("oldgen.max.mb", oldGenMax);
    }

    // ===================== 核心方法3：采集堆/非堆整体内存 =====================
    private static void collectHeapMemoryMetrics(Map<String, Object> metrics) {
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        // 堆内存
        MemoryUsage heapUsage = memoryBean.getHeapMemoryUsage();
        metrics.put("heap.used.mb", heapUsage.getUsed() / 1024 / 1024);
        metrics.put("heap.max.mb", heapUsage.getMax() / 1024 / 1024);
        metrics.put("heap.init.mb", heapUsage.getInit() / 1024 / 1024);
        // 非堆内存（如元空间）
        MemoryUsage nonHeapUsage = memoryBean.getNonHeapMemoryUsage();
        metrics.put("nonheap.used.mb", nonHeapUsage.getUsed() / 1024 / 1024);
        metrics.put("nonheap.max.mb", nonHeapUsage.getMax() / 1024 / 1024);
    }

    // ===================== 辅助方法：判断GC类型 =====================
    private static boolean isYoungGc(String gcName) {
        for (String keyword : YOUNG_GC_NAMES) {
            if (gcName.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isOldGc(String gcName) {
        for (String keyword : OLD_GC_NAMES) {
            if (gcName.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    // ===================== 测试方法 =====================
    public static void main(String[] args) throws InterruptedException {
        // 模拟Agent定时采集
        while (true) {
            for (int i = 0; i < 200; i++) {
                boolean[] booleans = new boolean[2000000];
            }
            Map<String, Object> gcMetrics = collect();
            System.out.println("=== GC指标（" + new Date() + "）===");
            gcMetrics.forEach((k, v) -> System.out.println(k + " = " + v));
            Thread.sleep(5000); // 每5秒采集一次
        }
    }
}