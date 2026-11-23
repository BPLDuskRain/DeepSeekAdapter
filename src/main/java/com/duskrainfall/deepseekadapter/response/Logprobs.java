package com.duskrainfall.deepseekadapter.response;

import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 对数概率信息
 */
public class Logprobs {
    /**
     * 一个包含输出 token 对数概率信息的列表
     */
    @Nullable
    private List<LogprobContent> content;
    /**
     * 一个包含输出 token 对数概率信息的列表（思维链）
     */
    @Nullable
    private List<LogprobContent> reasoningContent;

    @Nullable
    public List<LogprobContent> getContent() {
        return content;
    }
    public void setContent(@Nullable List<LogprobContent> content) {
        this.content = content;
    }

    @Nullable
    public List<LogprobContent> getReasoningContent() {
        return reasoningContent;
    }
    public void setReasoningContent(@Nullable List<LogprobContent> reasoningContent) {
        this.reasoningContent = reasoningContent;
    }
}
