package com.duskrainfall.deepseekadapter.response;

import org.jetbrains.annotations.Nullable;

/**
 * completion tokens 的详细信息
 */
public class CompletionTokensDetails {
    /**
     * 推理模型所产生的思维链 token 数量
     */
    @Nullable
    private Integer reasoningTokens;
    /**
     * DeepSeek 扩展字段
     * 安全审核产生的 token 数，已包含在 completion_tokens 中
     */
    @Nullable
    private Integer safetyTokens;

    @Nullable
    public Integer getReasoningTokens() {
        return reasoningTokens;
    }
    public void setReasoningTokens(@Nullable Integer reasoningTokens) {
        this.reasoningTokens = reasoningTokens;
    }

    @Nullable
    public Integer getSafetyTokens() {
        return safetyTokens;
    }
    public void setSafetyTokens(@Nullable Integer safetyTokens) {
        this.safetyTokens = safetyTokens;
    }
}
