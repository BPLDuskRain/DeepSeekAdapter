package com.duskrainfall.deepseekadapter.httpclient;

import okhttp3.ConnectionPool;
import okhttp3.Dispatcher;
import okhttp3.OkHttpClient;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * 静态持有单例
 */
final class HttpClientHolder {
    /* 建立连接（含 TLS 握手）时间 */
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(10);
    /* 等待响应：非流式响应可能很慢 */
    private static final Duration READ_TIMEOUT = Duration.ofMinutes(5);
    /* 上传请求体时间 */
    private static final Duration WRITE_TIMEOUT = Duration.ofSeconds(30);

    private static final OkHttpClient INSTANCE = build();

    private HttpClientHolder() {}

    private static OkHttpClient build() {
        // 设置连接池并发线程数和连接池空闲连接保活时间
        ConnectionPool connectionPool = new ConnectionPool(
                8,
                5, TimeUnit.MINUTES
        );

        Dispatcher dispatcher = new Dispatcher();
        dispatcher.setMaxRequests(64); // 全局并发上限
        dispatcher.setMaxRequestsPerHost(8); // 对单域名并发

        return new OkHttpClient.Builder()
                .connectTimeout(CONNECT_TIMEOUT)
                .readTimeout(READ_TIMEOUT)
                .writeTimeout(WRITE_TIMEOUT)
                .callTimeout(Duration.ZERO) // 调用总时长不设
                .retryOnConnectionFailure(true) // 只在「连接层失败」时重试
                .connectionPool(connectionPool)
                .dispatcher(dispatcher)
                .build();
    }

    static OkHttpClient getInstance() {
        return INSTANCE;
    }
}
