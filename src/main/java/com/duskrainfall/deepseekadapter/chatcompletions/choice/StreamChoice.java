package com.duskrainfall.deepseekadapter.chatcompletions.choice;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;
import com.duskrainfall.deepseekadapter.chatcompletions.message.Message;
import com.duskrainfall.deepseekadapter.chatcompletions.message.content.ContentAnnotation;
import com.duskrainfall.deepseekadapter.chatcompletions.toolcall.ServerToolCall;
import com.duskrainfall.deepseekadapter.chatcompletions.toolcall.SingleServerToolCall;
import com.duskrainfall.deepseekadapter.chatcompletions.toolcall.StreamModelToolCall;
import com.fasterxml.jackson.annotation.JsonValue;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 流式返回的响应中一条可能的补全
 */
public class StreamChoice {
    /**
     * 流式返回的一个 completion 增量
     */
    public static class Delta {
        /**
         * 增量内容
         */
        @FieldStatus(nullable = true)
        @Nullable
        private String content;
        /**
         * 增量内容（思考）
         */
        @FieldStatus(nullable = true)
        @Nullable
        private String reasoningContent;
        /**
         * 角色，应为assistant
         */
        @FieldStatus
        @Nullable
        private Message.Role role;
        /**
         * 模型生成的 tool 调用
         * 每个 tool 调用的第一个 chunk 携带 id、type 和 function 字段
         * 后续 chunk 只携带 function 参数
         */
        @FieldStatus
        @Nullable
        private List<StreamModelToolCall> toolCalls;
        /**
         * content 中的引用
         * 使用联网工具时返回
         * 只在最后一个chunk中出现一次
         */
        @FieldStatus
        @Nullable
        private List<ContentAnnotation> annotations;
        /**
         * DeepSeek 扩展字段，使用联网工具时返回
         * 本次响应的服务端工具调用，每个元素是一步
         * 只在最后一个chunk中出现一次
         */
        @FieldStatus
        @Nullable
        private List<ServerToolCall> serverToolCalls;
        /**
         * DeepSeek 扩展字段 会话标题
         * title.enabled 为 true 时返回
         * 只在最后一个chunk中出现一次
         */
        @FieldStatus
        @Nullable
        private String title;
        /**
         * 请求中的图片未通过模型内容安全审核时，指出被拦截的图片
         * 只在最后一个chunk中出现一次
         */
        @FieldStatus
        @Nullable
        private String refusal;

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
        public Message.Role getRole() {
            return role;
        }
        public void setRole(@Nullable Message.Role role) {
            this.role = role;
        }

        @Nullable
        public List<StreamModelToolCall> getToolCalls() {
            return toolCalls;
        }
        public void setToolCalls(@Nullable List<StreamModelToolCall> toolCalls) {
            this.toolCalls = toolCalls;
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
    /**
     * 工具调用的过程
     */
    public static class ServerToolEvent {
        /**
         * 事件种类
         * step_reasoning_done 第 step 步的思考已输出完：在此之前输出、还没归属的思考都属于这一步
         * call_started 模型开始调用工具 带完整的 action
         * call_completed 模型完成工具调用 带 status 以及 sources、page 或 error，不带 signature
         */
        public enum Type {
            STEP_REASONING_DONE("step_reasoning_done"),
            CALL_STARTED("call_started"),
            CALL_COMPLETED("call_completed");

            private final String value;
            Type(String value) {
                this.value = value;
            }
            @JsonValue
            public String getValue() {
                return value;
            }
        }

        @FieldStatus(required = true)
        private Type type;
        /**
         * 调用步数
         */
        @FieldStatus(required = true)
        private Integer step;
        /**
         * 一步调用，开始带action，结束带返回值
         */
        @FieldStatus
        @Nullable
        private SingleServerToolCall call;

        public Type getType() {
            return type;
        }
        public void setType(Type type) {
            this.type = type;
        }

        public Integer getStep() {
            return step;
        }
        public void setStep(Integer step) {
            this.step = step;
        }

        @Nullable
        public SingleServerToolCall getCall() {
            return call;
        }
        public void setCall(@Nullable SingleServerToolCall call) {
            this.call = call;
        }
    }

    /**
     * 流式返回的一个 completion 增量
     */
    @FieldStatus(required = true)
    private Delta delta;
    /**
     * 一个 chunk 最多带一个事件
     */
    @FieldStatus
    @Nullable
    private ServerToolEvent serverToolEvent;
    /**
     * 该 choice 的对数概率信息
     */
    @FieldStatus(nullable = true)
    @Nullable
    private Choice.Logprobs logprobs;
    /**
     * 模型停止生成 token 的原因
     */
    @FieldStatus(required = true, nullable = true)
    @Nullable
    private Choice.FinishReason finishReason;
    /**
     * 这段回答属于哪一个选择
     */
    @FieldStatus(required = true)
    private Integer index;

    public Delta getDelta() {
        return delta;
    }
    public void setDelta(Delta delta) {
        this.delta = delta;
    }

    @Nullable
    public ServerToolEvent getServerToolEvent() {
        return serverToolEvent;
    }
    public void setServerToolEvent(@Nullable ServerToolEvent serverToolEvent) {
        this.serverToolEvent = serverToolEvent;
    }

    @Nullable
    public Choice.Logprobs getLogprobs() {
        return logprobs;
    }
    public void setLogprobs(@Nullable Choice.Logprobs logprobs) {
        this.logprobs = logprobs;
    }

    @Nullable
    public Choice.FinishReason getFinishReason() {
        return finishReason;
    }
    public void setFinishReason(@Nullable Choice.FinishReason finishReason) {
        this.finishReason = finishReason;
    }

    public Integer getIndex() {
        return index;
    }
    public void setIndex(Integer index) {
        this.index = index;
    }
}
