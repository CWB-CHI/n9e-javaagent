package com.ccc.n9e;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class TestHttpServer {
    public static void main(String[] args) throws IOException {
        // 1. 创建 HttpServer，绑定 5000 端口
        int port = 5000;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // 2. 注册接口路径（/test），处理所有请求（GET/POST 都支持）
        server.createContext("/test", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                // ========== 1. 打印请求基本信息 ==========
                System.out.println("===== 接收到请求 =====");
                System.out.println("请求方法：" + exchange.getRequestMethod());
                System.out.println("请求路径：" + exchange.getRequestURI());
                System.out.println("请求头：" + exchange.getRequestHeaders());

                // ========== 2. 读取并打印请求体（POST/PUT 等带数据的请求） ==========
                StringBuilder requestBody = new StringBuilder();
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        requestBody.append(line);
                    }
                }
                System.out.println("请求体数据：" + requestBody);

                // ========== 3. 响应客户端（测试用，返回固定内容） ==========
                String response = "已收到数据：" + requestBody;
                exchange.sendResponseHeaders(200, response.getBytes(StandardCharsets.UTF_8).length);
                exchange.getResponseBody().write(response.getBytes(StandardCharsets.UTF_8));
                exchange.getResponseBody().close();
            }
        });

        // 3. 启动服务
        server.start();
        System.out.println("测试 HTTP 服务已启动，端口：" + port + "，接口：http://localhost:" + port + "/test");
    }
}