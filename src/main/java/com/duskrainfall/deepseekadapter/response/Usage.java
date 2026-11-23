package com.duskrainfall.deepseekadapter.response;

import org.jetbrains.annotations.Nullable;

/**
 * 用量信息
 */
public class Usage {
    /**
     * 模型 completion 产生的 token 数
     */
    private Integer completionTokens;
    /**
     * 用户 prompt 所包含的 token 数
     */
    private Integer promptTokens;
    /**
     * prompt tokens 的详细信息
     */
    private PromptTokensDetails promptTokensDetails;
    /**
     * 用户 prompt 中，命中上下文缓存的 token 数
     */
    private Integer promptCacheHitTokens;
    /**
     * 用户 prompt 中，未命中上下文缓存的 token 数
     */
    private Integer promptCacheMissTokens;
    /**
     * 该请求中所有 token 的数量
     */
    private Integer totalTokens;
    /**
     * completion tokens 的详细信息
     */
    @Nullable
    private CompletionTokensDetails completionTokensDetails;
    /**
     * 服务端工具调用次数
     */
    @Nullable
    private ServerToolUse serverToolUse;

    public Integer getCompletionTokens() {
        return completionTokens;
    }
    public void setCompletionTokens(Integer completionTokens) {
        this.completionTokens = completionTokens;
    }

    public Integer getPromptTokens() {
        return promptTokens;
    }
    public void setPromptTokens(Integer promptTokens) {
        this.promptTokens = promptTokens;
    }

    public PromptTokensDetails getPromptTokensDetails() {
        return promptTokensDetails;
    }
    public void setPromptTokensDetails(PromptTokensDetails promptTokensDetails) {
        this.promptTokensDetails = promptTokensDetails;
    }

    public Integer getPromptCacheHitTokens() {
        return promptCacheHitTokens;
    }
    public void setPromptCacheHitTokens(Integer promptCacheHitTokens) {
        this.promptCacheHitTokens = promptCacheHitTokens;
    }

    public Integer getPromptCacheMissTokens() {
        return promptCacheMissTokens;
    }
    public void setPromptCacheMissTokens(Integer promptCacheMissTokens) {
        this.promptCacheMissTokens = promptCacheMissTokens;
    }

    public Integer getTotalTokens() {
        return totalTokens;
    }
    public void setTotalTokens(Integer totalTokens) {
        this.totalTokens = totalTokens;
    }

    @Nullable
    public CompletionTokensDetails getCompletionTokensDetails() {
        return completionTokensDetails;
    }
    public void setCompletionTokensDetails(@Nullable CompletionTokensDetails completionTokensDetails) {
        this.completionTokensDetails = completionTokensDetails;
    }

    @Nullable
    public ServerToolUse getServerToolUse() {
        return serverToolUse;
    }
    public void setServerToolUse(@Nullable ServerToolUse serverToolUse) {
        this.serverToolUse = serverToolUse;
    }
}
