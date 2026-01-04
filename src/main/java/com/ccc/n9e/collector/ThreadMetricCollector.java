package com.ccc.n9e.collector;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.util.HashMap;
import java.util.Map;

public class ThreadMetricCollector {

    public static Map<String, Object> collect() {
        ThreadMXBean threadMXBean = ManagementFactory.getThreadMXBean();
        long threadCount = threadMXBean.getThreadCount(); // 总线程数
        long daemonThreadCount = threadMXBean.getDaemonThreadCount(); // 守护线程数
        long deadlockCount = threadMXBean.findDeadlockedThreads() == null ? 0 : threadMXBean.findDeadlockedThreads().length; // 死锁线程数


        Map<String, Object> metric = new HashMap<>();
        metric.put("thread.count", threadCount);
        metric.put("thread.daemon.count", daemonThreadCount);
        metric.put("thread.deadlock.count", deadlockCount);
        return metric;
    }

}
