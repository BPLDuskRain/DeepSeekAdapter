package com.duskrainfall.deepseekadapter.chatcompletions.toolcall;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 服务端工具调用结果
 */
public class ServerToolCall {
    /**
     * 工具调用序号，从0开始
     */
    @FieldStatus(required = true)
    private Integer index;
    /**
     * 思考内容，仅在思考模式下存在
     */
    @FieldStatus
    @Nullable
    private String reasoningContent;
    /**
     * 这一步发起的调用，按发起顺序排列
     */
    @FieldStatus(required = true)
    private List<SingleServerToolCall> calls;

    public Integer getIndex() {
        return index;
    }
    public void setIndex(Integer index) {
        this.index = index;
    }

    @Nullable
    public String getReasoningContent() {
        return reasoningContent;
    }
    public void setReasoningContent(@Nullable String reasoningContent) {
        this.reasoningContent = reasoningContent;
    }

    public List<SingleServerToolCall> getCalls() {
        return calls;
    }
    public void setCalls(List<SingleServerToolCall> calls) {
        this.calls = calls;
    }
}
