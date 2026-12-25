package com.duskrainfall.deepseekadapter.exception;

import com.duskrainfall.deepseekadapter.chatcompletions.toolcall.ModelToolCall;
import com.duskrainfall.deepseekadapter.utils.ArgumentTransformer;
import org.jetbrains.annotations.NotNull;

/**
 * 工具调用失败，准备返回给模型重试
 */
public class ToolCallException extends RuntimeException {
    private static final int CAUSE_PREVIEW_LENGTH = 256;

    private final ModelToolCall modelToolCall;
    @NotNull
    private final String reason;

    public ToolCallException(String reason, ModelToolCall call) {
        this(reason, call, null);
    }
    public ToolCallException(String reason, ModelToolCall call, Throwable cause) {
        super(buildMessage(reason, call, cause), cause);
        this.modelToolCall = call;
        this.reason = (reason == null || reason.isBlank()) ? "No reason provided" : reason;
    }

    private static String buildMessage(String reason, ModelToolCall call, Throwable cause) {
        String causeString = cause == null ? "No cause provided" : cause.toString();
        if (causeString.isBlank()) causeString = "No cause provided";
        if (causeString.length() > CAUSE_PREVIEW_LENGTH) causeString = causeString.substring(0, CAUSE_PREVIEW_LENGTH);
        return "Tool call failed: " + reason + ". Model tool call: " + ArgumentTransformer.toJSON(call) + ". Cause: " + causeString;
    }

    public ModelToolCall getModelToolCall() {
        return modelToolCall;
    }

    @NotNull
    public String getReason() {
        return reason;
    }
}
