package com.duskrainfall.deepseekadapter.response;

/**
 * prompt tokens 的详细信息
 */
public class PromptTokensDetails {
    /**
     * 用户 prompt 中，命中上下文缓存的 token 数
     */
    private Integer cachedTokens;

    public Integer getCachedTokens() {
        return cachedTokens;
    }
    public void setCachedTokens(Integer cachedTokens) {
        this.cachedTokens = cachedTokens;
    }
}
