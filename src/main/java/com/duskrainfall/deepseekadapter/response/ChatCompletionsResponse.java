package com.duskrainfall.deepseekadapter.response;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;
import org.jetbrains.annotations.Nullable;

/**
 * 上下文补全API响应
 */
public abstract class ChatCompletionsResponse {

    public static final String NO_STREAM_OBJECT = "chat.completion";
    public static final String STREAM_OBJECT = "chat.completion.chunk";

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
     * 对象的类型，其值为
     * chat.completion（非流式）
     * chat.completion.chunk（流式）
     */
    @FieldStatus(required = true)
    private String object;
    /**
     * 该对话补全请求的用量信息
     * stream_options设为true时显式给出null的usage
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
