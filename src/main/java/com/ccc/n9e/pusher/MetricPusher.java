package com.ccc.n9e.pusher;

import java.util.Map;

public interface MetricPusher {
    void pushMetrics(Map<String, Object> metricMap);
}
