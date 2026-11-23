package com.duskrainfall.deepseekadapter.message;

import com.duskrainfall.deepseekadapter.toolcall.ServerToolCall;
import com.duskrainfall.deepseekadapter.toolcall.ModelToolCall;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * assistant消息
 * 和模型生成的 completion 消息同构
 */
public class AssistantMessage extends Message {
    /**
     * 消息内容
     */
    private String content = "";
    /**
     * 区分相同角色的参与者
     */
    @Nullable
    private String name;
    /**
     * 在思考模式下，思维链内容通过 reasoning_content 参数返回
     * 携带 tools 时，历史轮次的 reasoning_content 均应回传
     */
    @Nullable
    private String reasoningContent;
    /**
     * 模型生成的 tool 调用，原样回传
     */
    @Nullable
    private List<ModelToolCall> toolCalls;
    /**
     * DeepSeek 扩展字段
     * 此前响应中的 server_tool_calls，原样回传
     */
    @Nullable
    private List<ServerToolCall> serverToolCalls;

    public AssistantMessage() {
        super(Role.ASSISTANT);
    }

    public String getContent() {
        return content;
    }
    public void setContent(String content) {
        this.content = content;
    }

    @Nullable
    public String getName() {
        return name;
    }
    public void setName(@Nullable String name) {
        this.name = name;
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
    public void setToolCalls(@Nullable List<ModelToolCall> toolCalls) {
        this.toolCalls = toolCalls;
    }

    @Nullable
    public List<ServerToolCall> getServerToolCalls() {
        return serverToolCalls;
    }
    public void setServerToolCalls(@Nullable List<ServerToolCall> serverToolCalls) {
        this.serverToolCalls = serverToolCalls;
    }
}
