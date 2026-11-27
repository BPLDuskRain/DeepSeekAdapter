package com.duskrainfall.deepseekadapter.response;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;
import com.duskrainfall.deepseekadapter.message.CompletionMessage;
import com.fasterxml.jackson.annotation.JsonValue;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 上下文补全API响应
 */
public class ChatCompletionsResponse {
    private static final String OBJECT_TYPE = "chat.completion";

    public static class Choice {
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
    /**
     * 用量信息
     */
    public static class Usage {
        /**
         * prompt tokens 的详细信息
         */
        public static class PromptTokensDetails {
            /**
             * 用户 prompt 中，命中上下文缓存的 token 数
             */
            @FieldStatus
            @Nullable
            private Integer cachedTokens;

            @Nullable
            public Integer getCachedTokens() {
                return cachedTokens;
            }
            public void setCachedTokens(@Nullable Integer cachedTokens) {
                this.cachedTokens = cachedTokens;
            }
        }
        /**
         * completion tokens 的详细信息
         */
        public static class CompletionTokensDetails {
            /**
             * 推理模型所产生的思维链 token 数量
             */
            @FieldStatus
            @Nullable
            private Integer reasoningTokens;
            /**
             * DeepSeek 扩展字段
             * 安全审核产生的 token 数，已包含在 completion_tokens 中
             */
            @FieldStatus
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
        /**
         * 使用联网工具时返回
         * 搜索与抓取的次数
         * 各项计数均为零时省略
         */
        public static class ServerToolUse {
            /**
             * 搜索次数，不含图片搜索
             */
            @FieldStatus
            @Nullable
            private Integer toolSearch;
            /**
             * 网页抓取次数
             */
            @FieldStatus
            @Nullable
            private Integer toolFetch;
            /**
             * 图片搜索次数
             */
            @FieldStatus
            @Nullable
            private Integer toolImageSearch;

            @Nullable
            public Integer getToolSearch() {
                return toolSearch;
            }
            public void setToolSearch(@Nullable Integer toolSearch) {
                if (toolSearch != null && toolSearch < 0) {
                    throw new IllegalArgumentException("toolSearch cannot be less than 0");
                }
                this.toolSearch = toolSearch;
            }

            @Nullable
            public Integer getToolFetch() {
                return toolFetch;
            }
            public void setToolFetch(@Nullable Integer toolFetch) {
                if (toolFetch != null && toolFetch < 0) {
                    throw new IllegalArgumentException("toolFetch cannot be less than 0");
                }
                this.toolFetch = toolFetch;
            }

            @Nullable
            public Integer getToolImageSearch() {
                return toolImageSearch;
            }
            public void setToolImageSearch(@Nullable Integer toolImageSearch) {
                if (toolImageSearch != null && toolImageSearch < 0) {
                    throw new IllegalArgumentException("toolImageSearch cannot be less than 0");
                }
                this.toolImageSearch = toolImageSearch;
            }
        }

        /**
         * 模型 completion 产生的 token 数
         */
        @FieldStatus(required = true)
        private Integer completionTokens;
        /**
         * 用户 prompt 所包含的 token 数
         */
        @FieldStatus(required = true)
        private Integer promptTokens;
        /**
         * prompt tokens 的详细信息
         */
        @FieldStatus(required = true)
        private PromptTokensDetails promptTokensDetails;
        /**
         * 用户 prompt 中，命中上下文缓存的 token 数
         */
        @FieldStatus(required = true)
        private Integer promptCacheHitTokens;
        /**
         * 用户 prompt 中，未命中上下文缓存的 token 数
         */
        @FieldStatus(required = true)
        private Integer promptCacheMissTokens;
        /**
         * 该请求中所有 token 的数量
         */
        @FieldStatus(required = true)
        private Integer totalTokens;
        /**
         * completion tokens 的详细信息
         */
        @FieldStatus
        @Nullable
        private CompletionTokensDetails completionTokensDetails;
        /**
         * 服务端工具调用次数
         */
        @FieldStatus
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

    /**
     * 该对话的唯一标识符
     */
    @FieldStatus(required = true)
    private String id;
    /**
     * 模型生成的 completion 的选择列表
     */
    @FieldStatus(required = true)
    private List<Choice> choices;
    /**
     * 创建聊天完成时的 Unix 时间戳（以秒为单位）
     */
    @FieldStatus(required = true)
    private Long created;
    /**
     * 生成该 completion 的模型名
     */
    @FieldStatus(required = true)
    private String model;
    /**
     * 模型后端配置记录
     */
    @FieldStatus(required = true)
    private String systemFingerprint;
    /**
     * 对象的类型, 其值为 chat.completion
     */
    @FieldStatus(required = true)
    private String object;
    /**
     * 该对话补全请求的用量信息
     */
    @FieldStatus
    @Nullable
    private Usage usage;


    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }

    public List<Choice> getChoices() {
        return choices;
    }
    public void setChoices(List<Choice> choices) {
        this.choices = choices;
    }

    public Long getCreated() {
        return created;
    }
    public void setCreated(Long created) {
        this.created = created;
    }

    public String getModel() {
        return model;
    }
    public void setModel(String model) {
        this.model = model;
    }

    public String getSystemFingerprint() {
        return systemFingerprint;
    }
    public void setSystemFingerprint(String systemFingerprint) {
        this.systemFingerprint = systemFingerprint;
    }

    public String getObject() {
        return object;
    }
    public void setObject(String object) {
        if (!OBJECT_TYPE.equals(object)) throw new IllegalArgumentException("Invalid object type: " + object);
        this.object = object;
    }

    @Nullable
    public Usage getUsage() {
        return usage;
    }
    public void setUsage(@Nullable Usage usage) {
        this.usage = usage;
    }
}
