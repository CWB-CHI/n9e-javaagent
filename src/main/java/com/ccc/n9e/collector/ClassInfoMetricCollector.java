package com.ccc.n9e.collector;

import java.lang.management.ClassLoadingMXBean;
import java.lang.management.ManagementFactory;
import java.util.HashMap;
import java.util.Map;

public class ClassInfoMetricCollector {

    public static Map<String, Object> collect() {
        ClassLoadingMXBean classLoad = ManagementFactory.getClassLoadingMXBean();
        Map<String, Object> metric = new HashMap<>();
        metric.put("class.loaded.total.count", classLoad.getTotalLoadedClassCount());
        metric.put("class.loaded.count", classLoad.getLoadedClassCount());
        metric.put("class.unloaded.count", classLoad.getUnloadedClassCount());
        return metric;
    }
}
