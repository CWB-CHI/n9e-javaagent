package com.ccc.n9e;

import com.ccc.n9e.collector.ClassInfoMetricCollector;
import com.ccc.n9e.collector.GcMetricCollector;
import com.ccc.n9e.collector.ThreadMetricCollector;
import com.ccc.n9e.log.AgentLogger;
import com.ccc.n9e.pusher.OpentsdbMetricPusher;

import java.lang.instrument.Instrumentation;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 夜莺上报JavaAgent入口
 */
public class N9eAgent {
    public static final AgentLogger log = AgentLogger.getLogger(N9eAgent.class);

    private static final int PERIOD = 60;

    // Agent启动时执行
    public static void premain(String agentArgs, Instrumentation inst) {
        log.info("=== 夜莺Agent启动开始 ===");

        // 初始化线程池+定时任务
        ScheduledExecutorService executor = Executors.newScheduledThreadPool(1, r -> {
            Thread thread = new Thread(r);
            thread.setName("n9e-agent-metric-push-thread");
            thread.setDaemon(true);
            thread.setUncaughtExceptionHandler((t, e) -> {
                log.error("Agent线程异常：" + t.getName() + "，错误：" + e.getMessage(), e);
            });
            return thread;
        });

        executor.scheduleAtFixedRate(() -> {
                    try {
                        Map<String, Object> metricMap = new HashMap<>();
                        // 采集类加载指标
                        metricMap.putAll(ClassInfoMetricCollector.collect());
                        // 采集线程指标
                        metricMap.putAll(ThreadMetricCollector.collect());
                        // 采集GC指标
                        metricMap.putAll(GcMetricCollector.collect());
                        // 添加进程存活状态
                        metricMap.put("process.alive", 1);
                        new OpentsdbMetricPusher().pushMetrics(metricMap);
                    } catch (Throwable e) {
                        log.error("Agent定时任务异常：" + e.getMessage(), e);
                    }
                },
                0, PERIOD, TimeUnit.SECONDS
        );

        // 验证线程启动
        log.info("=== 夜莺Agent定时线程已启动，线程名：n9e-agent-metric-push-thread ===");
    }


}