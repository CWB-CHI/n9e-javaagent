package com.ccc.n9e.pusher;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ccc.n9e.log.AgentLogger;
import com.ccc.n9e.utils.LocalIpUtils;
import okhttp3.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 采集线程指标并推送至夜莺
 */
public class OpentsdbMetricPusher implements MetricPusher {
    private static final AgentLogger log = AgentLogger.getLogger(OpentsdbMetricPusher.class);

    private static final String N9E_PUSH_URL = System.getProperty("n9e_server", "http://127.0.0.1:17000/opentsdb/put");
    private static final String ENDPOINT = LocalIpUtils.getFirstValidLocalIp();
    private static final String SERVICE_NAME = getServiceName();

    private static String getServiceName() {
        try {
            String serviceName = System.getenv("n9e_service");
            if (serviceName != null && !serviceName.trim().isEmpty()) {
                return serviceName;
            }
        } catch (Throwable ignore) {
        }
        return System.getProperty("n9e_service", "unknown");
    }

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private static final OkHttpClient HTTP_CLIENT = new OkHttpClient().newBuilder()
            .connectTimeout(5, java.util.concurrent.TimeUnit.SECONDS) // 连接超时
            .readTimeout(5, java.util.concurrent.TimeUnit.SECONDS)    // 读取超时
            .build();
    private static final MediaType JSON_MEDIA_TYPE = MediaType.parse("application/json; charset=utf-8");


    // 推送线程指标
    public void pushMetrics(Map<String, Object> metricMap) {
        try {
            List<Map<String, Object>> metrics = new ArrayList<>();
            long timestamp = System.currentTimeMillis() / 1000;
            for (Map.Entry<String, Object> entry : metricMap.entrySet()) {
                metrics.add(buildMetric(entry.getKey(), timestamp, entry.getValue()));
            }

            // 推送至夜莺
            String requestBody = OBJECT_MAPPER.writeValueAsString(metrics);
            log.info("推送数据:" + requestBody);
            RequestBody body = RequestBody.create(requestBody, JSON_MEDIA_TYPE);
            Request request = new Request.Builder()
                    .url(N9E_PUSH_URL)
                    .post(body)
                    .header("Content-Type", "application/json; charset=utf-8")
                    .build();

            try (Response response = HTTP_CLIENT.newCall(request).execute()) {
                int statusCode = response.code();
                String responseBody = response.body() != null ? response.body().string() : "";
                log.info("推送 url：" + N9E_PUSH_URL + "，statusCode：" + statusCode + "，响应：" + responseBody);
            }
        } catch (Throwable e) {
            log.error("Agent采集/推送异常：" + e.getMessage(), e);
        }
    }


    // 构造单条指标
    private static Map<String, Object> buildMetric(String metricName, long timestamp, Object value) {
        Map<String, Object> metric = new HashMap<>();
        metricName = ("jvm." + metricName).replace(".", "_");
        metric.put("metric", metricName);
        metric.put("timestamp", timestamp);
//        metric.put("endpoint", ENDPOINT);
        metric.put("value", value);

        Map<String, String> tags = new HashMap<>();
        tags.put("service", SERVICE_NAME);
        tags.put("ident", ENDPOINT);
        metric.put("tags", tags);
        return metric;
    }


}