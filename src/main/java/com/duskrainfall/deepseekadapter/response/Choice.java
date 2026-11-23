package com.duskrainfall.deepseekadapter.response;

import com.duskrainfall.deepseekadapter.message.CompletionMessage;
import com.fasterxml.jackson.annotation.JsonValue;
import org.jetbrains.annotations.Nullable;

public class Choice {
    /**
     * stop：模型自然停止生成，或遇到 stop 序列中列出的字符串。
     * length ：输出长度达到了模型上下文长度限制，或达到了 max_tokens 的限制。
     * content_filter：输出内容因触发过滤策略而被过滤。
     * tool_calls：模型进行了工具调用。
     * insufficient_system_resource：系统推理资源不足，生成被打断。
     * aborted：生成过程被中断
     */
    public enum FinishReason {
        STOP("stop"),
        LENGTH("length"),
        CONTENT_FILTER("content_filter"),
        TOOL_CALLS("tool_calls"),
        INSUFFICIENT_SYSTEM_RESOURCE("insufficient_system_resource"),
        ABORTED("aborted");

        private final String value;
        FinishReason(String value) {
            this.value = value;
        }
        @JsonValue
        public String getValue() {
            return value;
        }
    }

    /**
     * 模型停止生成 token 的原因
     */
    private FinishReason finishReason;
    /**
     * 该 completion 在模型生成的 completion 的选择列表中的索引
     */
    private Integer index;
    /**
     * 模型生成的 completion 消息
     */
    private CompletionMessage message;
    /**
     * 该 choice 的对数概率信息
     */
    @Nullable
    private Logprobs logprobs;


    public FinishReason getFinishReason() {
        return finishReason;
    }
    public void setFinishReason(FinishReason finishReason) {
        this.finishReason = finishReason;
    }

    public Integer getIndex() {
        return index;
    }
    public void setIndex(Integer index) {
        this.index = index;
    }

    public CompletionMessage getMessage() {
        return message;
    }
    public void setMessage(CompletionMessage message) {
        this.message = message;
    }

    @Nullable
    public Logprobs getLogprobs() {
        return logprobs;
    }
    public void setLogprobs(@Nullable Logprobs logprobs) {
        this.logprobs = logprobs;
    }
}
