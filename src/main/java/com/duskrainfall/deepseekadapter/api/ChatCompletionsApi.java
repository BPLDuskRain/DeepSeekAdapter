package com.duskrainfall.deepseekadapter.api;

import com.duskrainfall.deepseekadapter.api.listener.ChatCompletionsListener;
import com.duskrainfall.deepseekadapter.api.streamlistener.ChatCompletionsStreamListener;
import com.duskrainfall.deepseekadapter.httpclient.HttpSender;
import com.duskrainfall.deepseekadapter.message.*;
import com.duskrainfall.deepseekadapter.request.ChatCompletionsRequest;
import com.duskrainfall.deepseekadapter.response.ChatCompletionsNoStreamResponse;
import com.duskrainfall.deepseekadapter.response.ChatCompletionsStreamResponse;
import com.duskrainfall.deepseekadapter.tool.Tool;
import com.duskrainfall.deepseekadapter.toolcall.ModelToolCall;
import com.duskrainfall.deepseekadapter.utils.FunctionContainer;
import com.duskrainfall.deepseekadapter.utils.StreamAccumulator;
import com.duskrainfall.deepseekadapter.utils.ToolAnalyser;
import com.duskrainfall.deepseekadapter.utils.ToolCallAnalyser;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * ChatCompletions API
 * 一个对象对应一套上下文
 * 线程不安全
 */
public class ChatCompletionsApi {

    private static final String BASE_URL = "https://api.deepseek.com/chat/completions";

    private static final int MAX_DEPTH = 8;

    private final HttpSender httpSender;

    private final List<Message> messages = new ArrayList<>();

    private final List<Tool> tools = new ArrayList<>();

    private final FunctionContainer functionContainer = new FunctionContainer();

    private final ToolAnalyser toolAnalyser = new ToolAnalyser(functionContainer);

    private final ToolCallAnalyser toolCallAnalyser = new ToolCallAnalyser(functionContainer);

    private SystemMessage systemMessage;

    private CompletionMessage lastMessage;

    private LatestReminderMessage latestReminderMessage;

    public ChatCompletionsApi(String apiKeyName) {
        this.httpSender = new HttpSender(BASE_URL, apiKeyName);
    }

    /**
     * 单次会话-非流式
     * @param model 模型名
     * @param userMessageString 用户消息
     * @return 非流式响应
     */
    public ChatCompletionsNoStreamResponse singleChat(
            ChatCompletionsRequest.Model model,
            String userMessageString
    ) {
        if (model == null) throw new IllegalArgumentException("Model must be notnull.");
        if (userMessageString == null) throw new IllegalArgumentException("User message must be notnull.");

        return chat(new ChatCompletionsRequest(model, buildSingleMessages(userMessageString), tools));
    }

    /**
     * 单次会话-流式
     * 返回原始流，需要调用方自行遍历流取出数据
     * @param model 模型名
     * @param userMessageString 用户消息
     * @return 流式响应流
     */
    public ChatCompletionsStream streamSingleChat(
            ChatCompletionsRequest.Model model,
            String userMessageString
    ) {
        if (model == null) throw new IllegalArgumentException("Model must be notnull.");
        if (userMessageString == null) throw new IllegalArgumentException("User message must be notnull.");

        return streamChat(new ChatCompletionsRequest(model, buildSingleMessages(userMessageString), tools));
    }
    /**
     * 单次会话-流式
     * 传入监听器自动处理
     * @param model 模型名
     * @param userMessageString 用户消息
     * @param listener 监听器
     */
    public void streamSingleChat(
            ChatCompletionsRequest.Model model,
            String userMessageString,
            ChatCompletionsStreamListener listener
    ) {
        if (listener == null) throw new IllegalArgumentException("Listener must be notnull.");

        try {
            ChatCompletionsNoStreamResponse response = consumeStream(streamSingleChat(model, userMessageString), listener);
            listener.onComplete(response);
        } catch (Exception e) {
            listener.onError(e); throw e;
        }
    }

    private List<Message> buildSingleMessages(String userMessageString) {
        // 单次会话不复用、也不写入持久历史
        List<Message> requestMessages = new ArrayList<>(3);
        if (systemMessage != null) requestMessages.add(systemMessage);

        if (latestReminderMessage != null) requestMessages.add(latestReminderMessage);
        requestMessages.add(new UserMessage(userMessageString));
        return requestMessages;
    }

    private ChatCompletionsNoStreamResponse consumeStream(ChatCompletionsStream stream, ChatCompletionsStreamListener listener) {
        try (stream) {
            StreamAccumulator accumulator = new StreamAccumulator();
            listener.onStart();
            for (ChatCompletionsStreamResponse chunk : stream) {
                accumulator.accept(chunk);
                listener.onChunk(chunk);
            }
            return accumulator.build();
        }
    }

    /**
     * 多轮会话-非流式-用户轮
     * 需手动设置lastMessage
     * @param model 模型名
     * @param userMessageString 用户消息
     * @return 非流式响应
     */
    public ChatCompletionsNoStreamResponse multiChat(
            ChatCompletionsRequest.Model model,
            String userMessageString
    ) {
        if (model == null) throw new IllegalArgumentException("Model must be notnull.");
        if (userMessageString == null) throw new IllegalArgumentException("User message must be notnull.");

        int index = messages.size();
        try {
            return chat(new ChatCompletionsRequest(model, buildMultiMessages(userMessageString), tools));
        } catch (RuntimeException e) {
            rollback(index); throw e;
        }
    }
    /**
     * 多轮会话-非流式-工具轮
     * 需手动设置lastMessage
     * @param model 模型名
     * @param toolMessages 调用结果
     * @return 非流式响应
     */
    public ChatCompletionsNoStreamResponse multiChat(
            ChatCompletionsRequest.Model model,
            List<ToolMessage> toolMessages
    ) {
        if (model == null) throw new IllegalArgumentException("Model must be notnull.");

        int index = messages.size();
        try {
            return chat(new ChatCompletionsRequest(model, buildMultiMessages(toolMessages), tools));
        } catch (RuntimeException e) {
            rollback(index); throw e;
        }
    }
    /**
     * 多轮会话-非流式-自动
     * 自动设置lastMessage
     * 依赖传入的监听器进行业务处理
     * @param model 模型名
     * @param userMessageString 用户消息
     * @param listener 监听器
     * @return 非流式响应
     */
    public ChatCompletionsNoStreamResponse multiChat(
            ChatCompletionsRequest.Model model,
            String userMessageString,
            ChatCompletionsListener listener
    ) {
        if (listener == null) throw new IllegalArgumentException("Listener must be notnull.");

        // 进入工具调用循环：入口是用户轮
        try {
            int depth = 0;

            ChatCompletionsNoStreamResponse response = multiChat(model, userMessageString);
            while (true) {
                listener.onStart();
                ChatCompletionsResult result = ChatCompletionsResult.of(response);
                lastMessage = result.getMessage();
                listener.onComplete(response);

                if (!result.isToolCall() || depth >= MAX_DEPTH) break;
                // 进入下一轮工具调用
                depth++;
                response = multiChat(model, executeTools(result.getToolCalls()));
            }
            return response;
        } catch (Exception e) {
            listener.onError(e); throw e;
        }
    }

    /**
     * 多轮会话-流式-用户轮
     * 需先设置lastMessage
     * 返回原始流，需要调用方自行遍历流取出数据
     * @param model 模型名
     * @param userMessageString 用户消息
     * @return 流式响应流
     */
    public ChatCompletionsStream streamMultiChat(
            ChatCompletionsRequest.Model model,
            String userMessageString
    ) {
        if (model == null) throw new IllegalArgumentException("Model must be notnull.");
        if (userMessageString == null) throw new IllegalArgumentException("User message must be notnull.");

        int index = messages.size();
        try {
            return streamChat(new ChatCompletionsRequest(model, buildMultiMessages(userMessageString), tools));
        } catch (RuntimeException e) {
            rollback(index); throw e;
        }
    }
    /**
     * 多轮会话-流式-工具轮
     * 需先设置lastMessage
     * 返回原始流，需要调用方自行遍历流取出数据
     * @param model 模型名
     * @param toolMessages 调用结果
     * @return 流式响应流
     */
    public ChatCompletionsStream streamMultiChat(
            ChatCompletionsRequest.Model model,
            List<ToolMessage> toolMessages
    ) {
        if (model == null) throw new IllegalArgumentException("Model must be notnull.");

        int index = messages.size();
        try {
            return streamChat(new ChatCompletionsRequest(model, buildMultiMessages(toolMessages), tools));
        } catch (RuntimeException e) {
            rollback(index); throw e;
        }
    }
    /**
     * 多轮会话-流式-自动
     * 自动设置lastMessage
     * 依赖传入的监听器进行业务处理
     * @param model 模型名
     * @param userMessageString 用户消息
     * @param listener 监听器
     */
    public void streamMultiChat(
            ChatCompletionsRequest.Model model,
            String userMessageString,
            ChatCompletionsStreamListener listener
    ) {
        if (listener == null) throw new IllegalArgumentException("Listener must be notnull.");

        try {
            int depth = 0;

            ChatCompletionsStream stream = streamMultiChat(model, userMessageString);
            // 进入流解析循环：入口是用户轮
            while (true) {
                ChatCompletionsNoStreamResponse response = consumeStream(stream, listener);
                ChatCompletionsResult result = ChatCompletionsResult.of(response);
                lastMessage = result.getMessage();
                listener.onComplete(response);

                if (!result.isToolCall() || depth >= MAX_DEPTH) break;
                // 进入下一轮工具调用
                depth++;
                stream = streamMultiChat(model, executeTools(result.getToolCalls()));
            }
        } catch (Exception e) {
            listener.onError(e); throw e;
        }
    }

    private List<Message> buildMultiMessages(String userMessageString) {
        initSystemMessage();
        return mergeUserCycle(userMessageString);
    }
    private List<Message> buildMultiMessages(List<ToolMessage> toolMessages) {
        initSystemMessage();
        return mergeToolCycle(toolMessages);
    }

    private void initSystemMessage() {
        if (messages.isEmpty()) {
            if (systemMessage != null) messages.add(systemMessage);
        }
    }
    private List<Message> mergeUserCycle(String userMessageString) {
        if (lastMessage != null) messages.add(lastMessage.cloneTo(AssistantMessage.class));

        List<Message> requestMessages = new ArrayList<>(messages.size() + 2);
        requestMessages.addAll(messages);
        if (latestReminderMessage != null) requestMessages.add(latestReminderMessage);

        Message userMessage = new UserMessage(userMessageString);
        requestMessages.add(userMessage);
        messages.add(userMessage);

        return requestMessages;
    }
    private List<Message> mergeToolCycle(List<ToolMessage> toolMessages) {
        if (lastMessage == null) throw new IllegalArgumentException("Last message must be notnull.");
        messages.add(lastMessage.cloneTo(AssistantMessage.class));

        if (toolMessages != null) messages.addAll(toolMessages);
        return new ArrayList<>(messages);
    }

    private void rollback(int index) {
        while (messages.size() > index) {
            messages.remove(messages.size() - 1);
        }
    }

    /**
     * 基础非流式调用
     * @param request ChatCompletions API 请求
     * @return 非流式响应
     */
    public ChatCompletionsNoStreamResponse chat(ChatCompletionsRequest request) {
        if (request == null) throw new IllegalArgumentException("Request must be notnull.");
        request.setStream(false);
        request.setStreamOptions(null);
        return httpSender.post(request).getBodyAs(ChatCompletionsNoStreamResponse.class);
    }

    /**
     * 基础流式调用
     * @param request ChatCompletions API 请求
     * @return 流式响应流
     */
    public ChatCompletionsStream streamChat(ChatCompletionsRequest request) {
        if (request == null) throw new IllegalArgumentException("Request must be notnull.");
        request.setStream(true);
        return new ChatCompletionsStream(httpSender.streamPost(request));
    }

    /**
     * 将对象标注的工具方法加入工具列表
     * @param bean 实例对象
     */
    public void addTools(Object bean) {
        toolAnalyser.addTools(bean, tools);
    }
    /**
     * 将该类标注的工具方法加入工具列表
     * @param clazz Class对象
     */
    public void addTools(Class<?> clazz) {
        toolAnalyser.addTools(clazz, tools);
    }
    /**
     * 清空工具列表
     */
    public void clearTools() {
        tools.clear();
        functionContainer.clear();
    }

    /**
     * 执行传入的工具调用
     * @param toolCalls 模型工具调用
     * @return 工具消息
     */
    public List<ToolMessage> executeTools(List<ModelToolCall> toolCalls) {
        List<ToolMessage> toolMessages = new ArrayList<>();
        Map<String, String> execute = toolCallAnalyser.execute(toolCalls);
        for (Map.Entry<String, String> entry : execute.entrySet()) {
            toolMessages.add(new ToolMessage(entry.getKey(), entry.getValue()));
        }
        return toolMessages;
    }

    public HttpSender getHttpSender() {
        return httpSender;
    }

    public List<Message> getMessages() {
        return messages;
    }

    public List<Tool> getTools() {
        return Collections.unmodifiableList(tools);
    }

    public ToolAnalyser getToolAnalyser() {
        return toolAnalyser;
    }

    public ToolCallAnalyser getToolCallAnalyser() {
        return toolCallAnalyser;
    }

    public SystemMessage getSystemMessage() {
        return systemMessage;
    }
    public void setSystemMessage(SystemMessage systemMessage) {
        this.systemMessage = systemMessage;
    }

    public CompletionMessage getLastMessage() {
        return lastMessage;
    }
    public void setLastMessage(CompletionMessage lastMessage) {
        this.lastMessage = lastMessage;
    }

    public LatestReminderMessage getLatestReminderMessage() {
        return latestReminderMessage;
    }
    public void setLatestReminderMessage(LatestReminderMessage latestReminderMessage) {
        this.latestReminderMessage = latestReminderMessage;
    }
}
