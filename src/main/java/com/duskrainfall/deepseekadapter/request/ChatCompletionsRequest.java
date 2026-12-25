package com.duskrainfall.deepseekadapter.request;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;
import com.duskrainfall.deepseekadapter.chatcompletions.message.Message;
import com.duskrainfall.deepseekadapter.chatcompletions.toolcall.NamedToolChoice;
import com.duskrainfall.deepseekadapter.chatcompletions.tool.Tool;
import com.duskrainfall.deepseekadapter.union.EnumOrObject;
import com.duskrainfall.deepseekadapter.union.ObjectOrArray;
import com.fasterxml.jackson.annotation.JsonValue;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 上下文补全API请求
 */
public class ChatCompletionsRequest {
    /**
     * 请使用 deepseek-flash 或 deepseek-v4-pro
     */
    public enum Model {
        DEEPSEEK_FLASH("deepseek-flash"),
        DEEPSEEK_V4_PRO("deepseek-v4-pro");

        private final String value;
        Model(String value) {
            this.value = value;
        }
        @JsonValue
        public String getValue() {
            return value;
        }
    }
    /**
     * 控制思考模式与非思考模式的转换
     */
    public static class Thinking {
        /**
         * 如果设为 enabled，则使用思考模式
         * 如果设为 disabled，则使用非思考模式
         */
        public enum Type {
            ENABLED("enabled"),
            DISABLED("disabled");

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

        public Type getType() {
            return type;
        }
        public void setType(Type type) {
            this.type = type;
        }
    }
    /**
     * none 关闭思考模式
     * low / high / max 开启思考模式
     * minimal 映射为 low，medium / xhigh 映射为 high，ultra 映射为 max
     */
    public enum ReasoningEffort {
        NONE("none"),
        MINIMAL("minimal"), LOW("low"),
        MEDIUM("medium"), HIGH("high"), XHIGH("xhigh"),
        MAX("max"), ULTRA("ultra");

        private final String value;
        ReasoningEffort(String value) {
            this.value = value;
        }
        @JsonValue
        public String getValue() {
            return value;
        }
    }
    /**
     * 指定模型必须输出的格式。省略或 null 时使用普通文本
     */
    public static class ResponseFormat {
        /**
         * 选择普通文本或JSON模式
         */
        public enum Type {
            TEXT("text"),
            JSON_OBJECT("json_object");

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

        public Type getType() {
            return type;
        }
        public void setType(Type type) {
            this.type = type;
        }
    }
    /**
     * 流式输出相关选项
     */
    public static class StreamOptions {
        /**
         * 如果设置为 true，流式返回的所有块都会包含 usage 字段
         * 其中除最后一个块外，该字段的值均为 null
         */
        @FieldStatus
        @Nullable
        private Boolean includeUsage;

        @Nullable
        public Boolean getIncludeUsage() {
            return includeUsage;
        }
        public void setIncludeUsage(@Nullable Boolean includeUsage) {
            this.includeUsage = includeUsage;
        }
    }
    /**
     * none 意味着模型不会调用任何 tool，而是生成一条消息
     * auto 意味着模型可以选择生成一条消息或调用一个或多个 tool
     * required 意味着模型必须调用一个或多个 tool
     */
    public enum ToolChoice {
        NONE("none"),
        AUTO("auto"),
        REQUIRED("required");

        private final String value;
        ToolChoice(String value) {
            this.value = value;
        }
        @JsonValue
        public String getValue() {
            return value;
        }
    }
    /**
     * 风控检查选项
     */
    public static class SafetyCheck {
        /**
         * level 设为 high 时开启基础风控，审核模型的输入与输出
         */
        public enum Level {
            LOW("low"),
            HIGH("high");

            private final String value;
            Level(String value) {
                this.value = value;
            }
            @JsonValue
            public String getValue() {
                return value;
            }
        }

        @FieldStatus(required = true)
        private Level level;

        public Level getLevel() {
            return level;
        }
        public void setLevel(Level level) {
            this.level = level;
        }
    }
    /**
     * 响应会带上的简短会话标题
     */
    public static class Title {
        /**
         * 是否返回会话标题
         */
        @FieldStatus(required = true)
        private Boolean enabled;

        public Boolean getEnabled() {
            return enabled;
        }
        public void setEnabled(Boolean enabled) {
            this.enabled = enabled;
        }
    }

    private static final int MIN_MAX_TOKENS = 1;
    private static final int MAX_MAX_TOKENS = 393216;

    private static final int MIN_STOP = 1;
    private static final int MAX_STOP = 16;

    private static final double MIN_TEMPERATURE = 0;
    private static final double MAX_TEMPERATURE = 2;

    private static final double MIN_TOP_P = 0;
    private static final double MAX_TOP_P = 1;

    private static final int MIN_TOP_LOGPROBS = 0;
    private static final int MAX_TOP_LOGPROBS = 20;

    /**
     * 使用的模型的 ID
     */
    @FieldStatus(required = true)
    private Model model;
    /**
     * 对话的消息列表
     */
    @FieldStatus(required = true)
    private List<Message> messages;
    /**
     * 省略 thinking 或传 null 时，模式由 reasoning_effort 决定
     * 如果 reasoning_effort 也未提供，则默认开启思考模式
     * 提供此对象时，type 必填，其模式设置优先于 reasoning_effort
     */
    @FieldStatus(nullable = true)
    @Nullable
    private Thinking thinking;
    /**
     * 控制思考模式开关与思考强度
     */
    @FieldStatus
    @Nullable
    private ReasoningEffort reasoningEffort;
    /**
     * 限制一次请求中模型生成 completion 的最大 token 数
     * 未设置时，非思考模式默认 8K，思考模式默认 64K（reasoning_effort 为 max 时为 128K）
     */
    @FieldStatus(nullable = true)
    @Nullable
    private Integer maxTokens;
    /**
     * 提供此对象时，type 必填
     */
    @FieldStatus(nullable = true)
    @Nullable
    private ResponseFormat responseFormat;
    /**
     * 在遇到这些词时，API 将停止生成更多的 token
     * 单个词不能超过 512 字节（UTF-8 编码）（未校验）
     */
    @FieldStatus(nullable = true)
    @Nullable
    private ObjectOrArray<String> stop;
    /**
     * 如果设置为 true，将会以 SSE（server-sent events）的形式以流式发送消息增量
     */
    @FieldStatus(nullable = true)
    @Nullable
    private Boolean stream;
    /**
     * 必须与 stream: true 一起使用
     */
    @FieldStatus(nullable = true)
    @Nullable
    private StreamOptions streamOptions;
    /**
     * 采样温度
     * 取值为 (0, 2)
     * 思考模式不支持或受限
     */
    @FieldStatus(nullable = true)
    @Nullable
    private Double temperature;
    /**
     * 模型会考虑前 top_p 概率的 token 的结果
     * 取值为 [0, 1)
     * 对于现有模型效果有限，不建议设置
     */
    @FieldStatus(nullable = true)
    @Nullable
    private Double topP;
    /**
     * 模型可能会调用的 tool 的列表
     */
    @FieldStatus(nullable = true)
    @Nullable
    private List<Tool> tools;
    /**
     * 控制模型调用 tool 的行为
     * 思考模式下不支持指定
     */
    @FieldStatus(nullable = true)
    @Nullable
    private EnumOrObject toolChoice;
    /**
     * DeepSeek 扩展字段
     */
    @FieldStatus(nullable = true)
    @Nullable
    private SafetyCheck safetyCheck;
    /**
     * DeepSeek 扩展字段
     */
    @FieldStatus(nullable = true)
    @Nullable
    private Title title;
    /**
     * 是否返回所输出 token 的对数概率
     */
    @FieldStatus(nullable = true)
    @Nullable
    private Boolean logprobs;
    /**
     * 指定每个输出位置返回输出概率 top N 的 token 的对数概率
     * 指定此参数时，logprobs 必须为 true
     */
    @FieldStatus(nullable = true)
    @Nullable
    private Integer topLogprobs;
    /**
     * 自定义的 user_id。建议仅使用英文字母、数字、下划线（_）和连字符（-）
     * UTF-8 编码后不得超过 512 字节（未校验）
     */
    @FieldStatus(nullable = true)
    @Nullable
    private String userId;

    public ChatCompletionsRequest(Model model, List<Message> messages) {
        this(model, messages, null);
    }

    public ChatCompletionsRequest(Model model, List<Message> messages, @Nullable List<Tool> tools) {
        this.model = model;
        this.messages = messages;
        this.tools = tools;
    }

    public Model getModel() {
        return model;
    }
    public void setModel(Model model) {
        this.model = model;
    }

    public List<Message> getMessages() {
        return messages;
    }
    public void setMessages(List<Message> messages) {
        this.messages = messages;
    }

    @Nullable
    public Thinking getThinking() {
        return thinking;
    }
    public void setThinking(@Nullable Thinking thinking) {
        this.thinking = thinking;
    }

    @Nullable
    public ReasoningEffort getReasoningEffort() {
        return reasoningEffort;
    }
    public void setReasoningEffort(@Nullable ReasoningEffort reasoning_effort) {
        this.reasoningEffort = reasoning_effort;
    }

    @Nullable
    public Integer getMaxTokens() {
        return maxTokens;
    }
    public void setMaxTokens(@Nullable Integer maxTokens) {
        if (maxTokens != null && (maxTokens < MIN_MAX_TOKENS || maxTokens > MAX_MAX_TOKENS)) {
            throw new IllegalArgumentException("maxTokens must be between " + MIN_MAX_TOKENS + " and " + MAX_MAX_TOKENS);
        }
        this.maxTokens = maxTokens;
    }

    @Nullable
    public ResponseFormat getResponseFormat() {
        return responseFormat;
    }
    public void setResponseFormat(@Nullable ResponseFormat responseFormat) {
        this.responseFormat = responseFormat;
    }

    @Nullable
    public ObjectOrArray<String> getStop() {
        return stop;
    }
    public void setStop(@Nullable ObjectOrArray<String> stop) {
        this.stop = stop;
    }
    public void setStopString(@Nullable String stop) {
        this.stop = (stop == null) ? null : ObjectOrArray.of(stop);
    }
    public void setStopStrings(@Nullable String[] stop) {
        if (stop != null && (stop.length < MIN_STOP || stop.length > MAX_STOP)) {
            throw new IllegalArgumentException("stop must be between " + MIN_STOP + " and " + MAX_STOP);
        }
        this.stop = (stop == null) ? null : ObjectOrArray.of(stop);
    }

    @Nullable
    public Boolean getStream() {
        return stream;
    }
    public void setStream(@Nullable Boolean stream) {
        this.stream = stream;
    }

    @Nullable
    public StreamOptions getStreamOptions() {
        return streamOptions;
    }
    public void setStreamOptions(@Nullable StreamOptions streamOptions) {
        this.streamOptions = streamOptions;
    }

    @Nullable
    public Double getTemperature() {
        return temperature;
    }
    public void setTemperature(@Nullable Double temperature) {
        if (temperature != null && (temperature < MIN_TEMPERATURE || temperature > MAX_TEMPERATURE)) {
            throw new IllegalArgumentException("temperature must be between " + MIN_TEMPERATURE + " and " + MAX_TEMPERATURE);
        }
        this.temperature = temperature;
    }

    @Nullable
    public Double getTopP() {
        return topP;
    }
    public void setTopP(@Nullable Double topP) {
        if (topP != null && (topP <= MIN_TOP_P || topP > MAX_TOP_P)) {
            throw new IllegalArgumentException("topP must be between " + MIN_TOP_P + " and " + MAX_TOP_P);
        }
        this.topP = topP;
    }

    @Nullable
    public List<Tool> getTools() {
        return tools;
    }
    public void setTools(@Nullable List<Tool> tools) {
        this.tools = tools;
    }

    @Nullable
    public EnumOrObject getToolChoice() {
        return toolChoice;
    }
    public void setToolChoice(@Nullable EnumOrObject toolChoice) {
        this.toolChoice = toolChoice;
    }
    public void setToolChoiceEnum(@Nullable ToolChoice toolChoice) {
        this.toolChoice = (toolChoice == null) ? null : EnumOrObject.of(toolChoice);
    }
    public void setToolChoiceNamed(@Nullable NamedToolChoice namedToolChoice) {
        this.toolChoice = (namedToolChoice == null) ? null : EnumOrObject.of(namedToolChoice);
    }

    @Nullable
    public SafetyCheck getSafetyCheck() {
        return safetyCheck;
    }
    public void setSafetyCheck(@Nullable SafetyCheck safetyCheck) {
        this.safetyCheck = safetyCheck;
    }

    @Nullable
    public Title getTitle() {
        return title;
    }
    public void setTitle(@Nullable Title title) {
        this.title = title;
    }

    @Nullable
    public Boolean getLogprobs() {
        return logprobs;
    }
    public void setLogprobs(@Nullable Boolean logprobs) {
        this.logprobs = logprobs;
    }

    @Nullable
    public Integer getTopLogprobs() {
        return topLogprobs;
    }
    public void setTopLogprobs(@Nullable Integer topLogprobs) {
        if (topLogprobs != null && (topLogprobs < MIN_TOP_LOGPROBS || topLogprobs > MAX_TOP_LOGPROBS)) {
            throw new IllegalArgumentException("topLogprobs must be between " + MIN_TOP_LOGPROBS + " and " + MAX_TOP_LOGPROBS);
        }
        this.topLogprobs = topLogprobs;
    }

    @Nullable
    public String getUserId() {
        return userId;
    }
    public void setUserId(@Nullable String userId) {
        this.userId = userId;
    }
}
