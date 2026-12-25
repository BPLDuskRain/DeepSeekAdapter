package com.duskrainfall.deepseekadapter.utils;

import com.duskrainfall.deepseekadapter.exception.ToolCallException;
import com.duskrainfall.deepseekadapter.function.JavaFunctionAndArgs;
import com.duskrainfall.deepseekadapter.chatcompletions.function.ModelCalledFunction;
import com.duskrainfall.deepseekadapter.chatcompletions.toolcall.ModelToolCall;

import java.lang.reflect.InvocationTargetException;
import java.util.*;

/**
 * 解析、检查并执行工具
 */
public final class ToolCallAnalyser {
    private final FunctionContainer functionContainer;

    public ToolCallAnalyser(FunctionContainer functionContainer) {
        this.functionContainer = functionContainer;
    }

    /**
     * 执行工具调用
     * 可由模型调整的失败调用返回{"error": ...}
     * @param toolCalls 工具调用列表
     * @return 工具调用结果
     */
    public Map<String, String> execute(List<ModelToolCall> toolCalls) {
        check(toolCalls);

        if (functionContainer.isEmpty())
            throw new IllegalArgumentException("No tools registered, call addTools() first");

        Map<String, String> results = new LinkedHashMap<>();

        for (ModelToolCall toolCall : toolCalls) {
            String result;
            try {
                result = ArgumentTransformer.toJSON(parse(toolCall).execute());
            } catch (ToolCallException e) {
                // 解析来自parse的ToolCallException
                Throwable original = e.getCause();
                String message = e.getReason();
                if (original != null) {
                    String cause = original.getMessage() == null ? original.toString() : original.getMessage();
                    message += ": " + cause;
                }
                result = ArgumentTransformer.toJSON(Map.of("error", message));
            } catch (Exception e) {
                // 解析来自execute的Exception
                Throwable throwable = e;
                if (throwable instanceof InvocationTargetException ite && ite.getTargetException() != null) {
                    throwable = ite.getTargetException();
                }
                String cause = throwable.getMessage() == null ? throwable.toString() : throwable.getMessage();
                String message = "Execution failed: " + cause;
                result = ArgumentTransformer.toJSON(Map.of("error", message));
            }
            results.put(toolCall.getId(), result);
        }
        return results;
    }

    // 快速检查，抛非法参数异常
    private static void check(List<ModelToolCall> toolCalls) {
        if (toolCalls == null || toolCalls.isEmpty())
            throw new IllegalArgumentException("No tool calls");

        Set<String> ids = new HashSet<>();
        for (ModelToolCall toolCall : toolCalls) {
            if (toolCall == null)
                throw new IllegalArgumentException("Tool call is null");

            String id = toolCall.getId();
            if (id == null)
                throw new IllegalArgumentException("Tool call id is null");
            if (!ids.add(id))
                throw new IllegalArgumentException("Tool call id already exists: " + id);

            if (toolCall.getType() == null)
                throw new IllegalArgumentException("Tool call type is null");
        }
    }

    // 只可抛工具调用异常
    private JavaFunctionAndArgs parse(ModelToolCall toolCall) {
        return switch (toolCall.getType()) {
            case FUNCTION -> callToFunction(toolCall);
            default -> throw new ToolCallException(
                    "Unsupported tool call type: " + toolCall.getType(), toolCall);
        };
    }

    private JavaFunctionAndArgs callToFunction(ModelToolCall toolCall) {
        ModelCalledFunction modelFunction = toolCall.getFunction();
        if (modelFunction == null) throw new ToolCallException("Tool call function is null", toolCall);

        String name = modelFunction.getName();
        if (name == null || name.isBlank()) throw new ToolCallException("Tool call function name is blank", toolCall);

        JavaFunctionAndArgs function = functionContainer.getFunction(name);
        if (function == null) throw new ToolCallException("No such function: " + name, toolCall);

        String arguments = modelFunction.getArguments();
        if (arguments == null || arguments.isBlank()) arguments = "{}";

        Object[] args;
        try {
            args = ArgumentTransformer.toArgs(arguments, function.getParams());
        } catch (RuntimeException e) {
            throw new ToolCallException("Invalid arguments", toolCall, e);
        }

        return new JavaFunctionAndArgs(function.getFunction(), function.getParams(), toolCall, args);
    }
}
