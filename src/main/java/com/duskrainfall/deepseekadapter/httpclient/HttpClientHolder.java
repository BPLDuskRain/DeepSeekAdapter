package com.duskrainfall.deepseekadapter.httpclient;

import okhttp3.OkHttpClient;

public final class HttpClientHolder {

    // 静态持有单例
    private static final OkHttpClient INSTANCE = new OkHttpClient();

    public static OkHttpClient getInstance() {
        return INSTANCE;
    }
}
