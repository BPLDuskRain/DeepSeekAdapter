package com.duskrainfall.deepseekadapter.api;

import com.duskrainfall.deepseekadapter.utils.ModelProvider;
import com.duskrainfall.deepseekadapter.httpclient.HttpSender;
import com.duskrainfall.deepseekadapter.response.ModelsResponse;

/**
 * 获取可用模型元信息
 */
public class ModelsApi {

    private final HttpSender httpSender;

    public ModelsApi(ModelProvider modelProvider, String apiKeyName) {
        String baseUrl = modelProvider.getModelsUrl();
        this.httpSender = new HttpSender(baseUrl, apiKeyName);
    }

    public ModelsResponse getModels() {
        return httpSender.get().getBodyAs(ModelsResponse.class);
    }

    public HttpSender getHttpSender() {
        return httpSender;
    }
}
