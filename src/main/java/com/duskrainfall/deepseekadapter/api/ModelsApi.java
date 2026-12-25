package com.duskrainfall.deepseekadapter.api;

import com.duskrainfall.deepseekadapter.httpclient.HttpSender;
import com.duskrainfall.deepseekadapter.response.ModelsResponse;
import com.duskrainfall.deepseekadapter.utils.ModelProvider;

/**
 * 获取可用模型元信息
 */
public class ModelsApi {

    private final HttpSender httpSender;

    public ModelsApi(ModelProvider modelProvider, String apiKeyName) {
        String url = ModelProvider.getModelsUrl(modelProvider);
        this.httpSender = new HttpSender(url, apiKeyName);
    }

    /**
     * 获取可用模型信息
     * @return 原始返回值
     */
    public ModelsResponse getModels() {
        return httpSender.get().getBodyAs(ModelsResponse.class);
    }

    public HttpSender getHttpSender() {
        return httpSender;
    }

    public void setBaseUrl(String baseUrl) {
        this.httpSender.setBase(baseUrl);
    }

    public void setApiKeyByName(String apiKeyName) {
        this.httpSender.setApiKeyByName(apiKeyName);
    }
}
