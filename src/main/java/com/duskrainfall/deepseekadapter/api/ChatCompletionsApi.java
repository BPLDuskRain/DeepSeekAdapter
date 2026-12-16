package com.duskrainfall.deepseekadapter.api;

import com.duskrainfall.deepseekadapter.httpclient.HttpSender;
import com.duskrainfall.deepseekadapter.message.*;
import com.duskrainfall.deepseekadapter.request.ChatCompletionsRequest;
import com.duskrainfall.deepseekadapter.response.ChatCompletionsNoStreamResponse;
import com.duskrainfall.deepseekadapter.tool.Tool;
import com.duskrainfall.deepseekadapter.toolcall.ModelToolCall;
import com.duskrainfall.deepseekadapter.utils.FunctionContainer;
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
     * 非流式单次会话
     * @param model 模型名
     * @param userMessageString 用户信息
     * @return 非流式响应
     */
    public ChatCompletionsNoStreamResponse singleChat(ChatCompletionsRequest.Model model, String userMessageString) {
        if (model == null) throw new IllegalArgumentException("Model must be notnull.");
        if (userMessageString == null) throw new IllegalArgumentException("User message must be notnull.");

        return chat(new ChatCompletionsRequest(model, buildSingleMessages(userMessageString), tools));
    }

    /**
     * 流式单次会话
     * @param model 模型名
     * @param userMessageString 用户信息
     * @return 流式响应流
     */
    public ChatCompletionsStream streamSingleChat(ChatCompletionsRequest.Model model, String userMessageString) {
        if (model == null) throw new IllegalArgumentException("Model must be notnull.");
        if (userMessageString == null) throw new IllegalArgumentException("User message must be notnull.");

        return streamChat(new ChatCompletionsRequest(model, buildSingleMessages(userMessageString), tools));
    }

    private List<Message> buildSingleMessages(String userMessageString) {
        // 单次会话不复用、也不写入持久历史
        List<Message> requestMessages = new ArrayList<>(3);
        if (systemMessage != null) requestMessages.add(systemMessage);

        if (latestReminderMessage != null) requestMessages.add(latestReminderMessage);
        requestMessages.add(new UserMessage(userMessageString));
        return requestMessages;
    }

    /**
     * 非流式多轮会话，用户轮，需先设置lastMessage
     * @param model 模型名
     * @param userMessageString 用户信息
     * @return 非流式响应
     */
    public ChatCompletionsNoStreamResponse multiChat(ChatCompletionsRequest.Model model, String userMessageString) {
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
     * 流式多轮会话，用户轮，需先设置lastMessage
     * @param model 模型名
     * @param userMessageString 用户信息
     * @return 流式响应流
     */
    public ChatCompletionsStream streamMultiChat(ChatCompletionsRequest.Model model, String userMessageString) {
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
     * 非流式多轮会话，工具轮
     * @param model 模型名
     * @param toolMessages 调用结果
     * @return 非流式响应
     */
    public ChatCompletionsNoStreamResponse multiChat(ChatCompletionsRequest.Model model, List<ToolMessage> toolMessages) {
        if (model == null) throw new IllegalArgumentException("Model must be notnull.");

        int index = messages.size();
        try {
            return chat(new ChatCompletionsRequest(model, buildMultiMessages(toolMessages), tools));
        } catch (RuntimeException e) {
            rollback(index); throw e;
        }
    }

    /**
     * 流式多轮会话，工具轮
     * @param model 模型名
     * @param toolMessages 调用结果
     * @return 流式响应流
     */
    public ChatCompletionsStream streamMultiChat(ChatCompletionsRequest.Model model, List<ToolMessage> toolMessages) {
        if (model == null) throw new IllegalArgumentException("Model must be notnull.");

        int index = messages.size();
        try {
            return streamChat(new ChatCompletionsRequest(model, buildMultiMessages(toolMessages), tools));
        } catch (RuntimeException e) {
            rollback(index); throw e;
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

    public ChatCompletionsNoStreamResponse chat(ChatCompletionsRequest request) {
        if (request == null) throw new IllegalArgumentException("Request must be notnull.");
        request.setStream(false);
        request.setStreamOptions(null);
        return httpSender.post(request).getBodyAs(ChatCompletionsNoStreamResponse.class);
    }

    public ChatCompletionsStream streamChat(ChatCompletionsRequest request) {
        if (request == null) throw new IllegalArgumentException("Request must be notnull.");
        request.setStream(true);
        return new ChatCompletionsStream(httpSender.streamPost(request));
    }

    private void rollback(int index) {
        while (messages.size() > index) {
            messages.remove(messages.size() - 1);
        }
    }

    public void addTools(Object bean) {
        toolAnalyser.addTools(bean, tools);
    }
    public void addTools(Class<?> clazz) {
        toolAnalyser.addTools(clazz, tools);
    }
    public void clearTools() {
        tools.clear();
        functionContainer.clear();
    }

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
