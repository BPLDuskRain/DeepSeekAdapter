package com.duskrainfall.deepseekadapter.chatcompletions.choice;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;
import com.duskrainfall.deepseekadapter.chatcompletions.message.CompletionMessage;
import com.fasterxml.jackson.annotation.JsonValue;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 返回的响应中一条可能的补全
 */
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
     * 对数概率信息
     */
    public static class Logprobs {
        /**
         * token 对数概率信息
         */
        public static class Logprob {
            /**
             * 输出的token
             */
            @FieldStatus(required = true)
            private String token;
            /**
             * 该 token 的对数概率
             * -9999.0 代表该 token 的输出概率极小
             */
            @FieldStatus(required = true)
            private Double logprob;
            /**
             * 一个包含该 token UTF-8 字节表示的整数列表
             * 如果 token 没有对应的字节表示，则该值为 null
             */
            @FieldStatus(required = true, nullable = true)
            @Nullable
            private Integer[] bytes;

            public String getToken() {
                return token;
            }
            public void setToken(String token) {
                this.token = token;
            }

            public Double getLogprob() {
                return logprob;
            }
            public void setLogprob(Double logprob) {
                this.logprob = logprob;
            }

            @Nullable
            public Integer[] getBytes() {
                return bytes;
            }
            public void setBytes(@Nullable Integer[] bytes) {
                this.bytes = bytes;
            }
        }
        /**
         * token 对数概率信息, 包含topN
         */
        public static class LogprobContent extends Logprob {
            /**
             * 在该输出位置上，输出概率 top N 的 token 的信息列表
             */
            @FieldStatus(required = true)
            private List<Logprob> topLogprobs;

            public List<Logprob> getTopLogprobs() {
                return topLogprobs;
            }
            public void setTopLogprobs(List<Logprob> topLogprobs) {
                this.topLogprobs = topLogprobs;
            }
        }

        /**
         * 一个包含输出 token 对数概率信息的列表
         * 在流式下只包含本token的信息
         */
        @FieldStatus(required = true, nullable = true)
        @Nullable
        private List<LogprobContent> content;
        /**
         * 一个包含输出 token 对数概率信息的列表（思维链）
         */
        @FieldStatus(nullable = true)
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

    /**
     * 模型停止生成 token 的原因
     */
    @FieldStatus(required = true)
    private FinishReason finishReason;
    /**
     * 该 completion 在模型生成的 completion 的选择列表中的索引
     */
    @FieldStatus(required = true)
    private Integer index;
    /**
     * 模型生成的 completion 消息
     */
    @FieldStatus(required = true)
    private CompletionMessage message;
    /**
     * 该 choice 的对数概率信息
     */
    @FieldStatus(required = true, nullable = true)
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
