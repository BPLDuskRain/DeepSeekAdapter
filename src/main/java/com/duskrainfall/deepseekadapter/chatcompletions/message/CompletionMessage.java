package com.duskrainfall.deepseekadapter.chatcompletions.message;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;
import com.duskrainfall.deepseekadapter.chatcompletions.message.content.ContentAnnotation;
import com.duskrainfall.deepseekadapter.chatcompletions.toolcall.ServerToolCall;
import com.duskrainfall.deepseekadapter.chatcompletions.toolcall.ModelToolCall;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 模型生成的 completion 消息
 * 与下一轮输入的assistant消息同构
 */
public class CompletionMessage extends Message {
    /**
     * 该 completion 的内容
     */
    @FieldStatus(required = true, nullable = true)
    @Nullable
    private String content;
    /**
     * 仅适用于思考模式
     * 内容为 assistant 消息中在最终答案之前的推理内容
     */
    @FieldStatus(nullable = true)
    @Nullable
    private String reasoningContent;
    /**
     * 模型生成的 tool 调用
     */
    @FieldStatus
    @Nullable
    private List<ModelToolCall> toolCalls;
    /**
     * content 中的引用
     * 使用联网工具时返回
     * 引用的展示信息按 URL 在 ServerToolCall.SingleServerToolCall.page/sources 中查找
     */
    @FieldStatus
    @Nullable
    private List<ContentAnnotation> annotations;
    /**
     * DeepSeek 扩展字段，使用联网工具时返回
     * 本次响应的服务端工具调用，每个元素是一步
     * 下一轮请求中原样回传
     */
    @FieldStatus
    @Nullable
    private List<ServerToolCall> serverToolCalls;
    /**
     * DeepSeek 扩展字段 会话标题
     * title.enabled 为 true 时返回
     */
    @FieldStatus
    @Nullable
    private String title;
    /**
     * 请求中的图片未通过模型内容安全审核时，指出被拦截的图片
     */
    @FieldStatus
    @Nullable
    private String refusal;

    public CompletionMessage() {
        super(Role.ASSISTANT);
    }

    @Nullable
    public String getContent() {
        return content;
    }
    public void setContent(@Nullable String content) {
        this.content = content;
    }

    @Nullable
    public String getReasoningContent() {
        return reasoningContent;
    }
    public void setReasoningContent(@Nullable String reasoningContent) {
        this.reasoningContent = reasoningContent;
    }

    @Nullable
    public List<ModelToolCall> getToolCalls() {
        return toolCalls;
    }
    public void setToolCalls(@Nullable List<ModelToolCall> modelToolCalls) {
        this.toolCalls = modelToolCalls;
    }

    @Nullable
    public List<ContentAnnotation> getAnnotations() {
        return annotations;
    }
    public void setAnnotations(@Nullable List<ContentAnnotation> annotations) {
        this.annotations = annotations;
    }

    @Nullable
    public List<ServerToolCall> getServerToolCalls() {
        return serverToolCalls;
    }
    public void setServerToolCalls(@Nullable List<ServerToolCall> serverToolCalls) {
        this.serverToolCalls = serverToolCalls;
    }

    @Nullable
    public String getTitle() {
        return title;
    }
    public void setTitle(@Nullable String title) {
        this.title = title;
    }

    @Nullable
    public String getRefusal() {
        return refusal;
    }
    public void setRefusal(@Nullable String refusal) {
        this.refusal = refusal;
    }
}
