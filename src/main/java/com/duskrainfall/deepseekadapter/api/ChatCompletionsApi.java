package com.duskrainfall.deepseekadapter.api;

import com.duskrainfall.deepseekadapter.api.listener.ChatCompletionsListener;
import com.duskrainfall.deepseekadapter.api.streamlistener.ChatCompletionsStreamListener;
import com.duskrainfall.deepseekadapter.chatcompletions.message.*;
import com.duskrainfall.deepseekadapter.httpclient.HttpSender;
import com.duskrainfall.deepseekadapter.request.ChatCompletionsRequest;
import com.duskrainfall.deepseekadapter.response.ChatCompletionsNoStreamResponse;
import com.duskrainfall.deepseekadapter.response.ChatCompletionsStreamResponse;
import com.duskrainfall.deepseekadapter.chatcompletions.tool.Tool;
import com.duskrainfall.deepseekadapter.chatcompletions.toolcall.ModelToolCall;
import com.duskrainfall.deepseekadapter.utils.FunctionContainer;
import com.duskrainfall.deepseekadapter.utils.StreamAccumulator;
import com.duskrainfall.deepseekadapter.utils.ToolAnalyser;
import com.duskrainfall.deepseekadapter.utils.ToolCallAnalyser;

import java.util.*;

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
     * 单次会话-非流式
     * 返回原始响应
     * @param request ChatCompletions API 请求
     * @return 非流式响应
     */
    public ChatCompletionsNoStreamResponse singleChat(ChatCompletionsRequest request) {
        if (request == null) throw new IllegalArgumentException("Request must be notnull.");
        return chat(request);
    }
    /**
     * 单次会话-非流式-最简请求
     * 返回原始响应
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

        return singleChat(new ChatCompletionsRequest(model, buildSingleMessages(userMessageString), tools));
    }

    /**
     * 单次会话-非流式
     * 传入监听器自动处理
     * @param request ChatCompletions API 请求
     * @param listener 监听器
     * @return 非流式响应
     */
    public ChatCompletionsNoStreamResponse singleChat(
            ChatCompletionsRequest request,
            ChatCompletionsListener listener
    ) {
        if (request == null) throw new IllegalArgumentException("Request must be notnull.");
        if (listener == null) throw new IllegalArgumentException("Listener must be notnull.");
        try {
            listener.onStart();
            ChatCompletionsNoStreamResponse response = singleChat(request);
            listener.onComplete(response);
            return response;
        } catch (Exception e) {
            listener.onError(e); throw e;
        }
    }
    /**
     * 单次会话-非流式-最简请求
     * 传入监听器自动处理
     * @param model 模型名
     * @param userMessageString 用户消息
     * @param listener 监听器
     * @return 非流式响应
     */
    public ChatCompletionsNoStreamResponse singleChat(
            ChatCompletionsRequest.Model model,
            String userMessageString,
            ChatCompletionsListener listener
    ) {
        if (model == null) throw new IllegalArgumentException("Model must be notnull.");
        if (userMessageString == null) throw new IllegalArgumentException("User message must be notnull.");
        if (listener == null) throw new IllegalArgumentException("Listener must be notnull.");

        return singleChat(new ChatCompletionsRequest(model, buildSingleMessages(userMessageString), tools), listener);
    }

    /**
     * 单次会话-流式
     * 返回原始流，需要调用方自行遍历流取出数据
     * @param request ChatCompletions API 请求
     * @return 流式响应流
     */
    public ChatCompletionsStream streamSingleChat(ChatCompletionsRequest request) {
        if (request == null) throw new IllegalArgumentException("Request must be notnull.");
        return streamChat(request);
    }
    /**
     * 单次会话-流式-最简请求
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

        return streamSingleChat(new ChatCompletionsRequest(model, buildSingleMessages(userMessageString), tools));
    }

    /**
     * 单次会话-流式
     * 传入监听器自动处理
     * @param request ChatCompletions API 请求
     * @param listener 监听器
     */
    public void streamSingleChat(
            ChatCompletionsRequest request,
            ChatCompletionsStreamListener listener
    ) {
        if (request == null) throw new IllegalArgumentException("Request must be notnull.");
        if (listener == null) throw new IllegalArgumentException("Listener must be notnull.");

        try {
            listener.onStart();
            ChatCompletionsNoStreamResponse response = consumeStream(streamSingleChat(request), listener);
            listener.onComplete(response);
        } catch (Exception e) {
            listener.onError(e); throw e;
        }
    }
    /**
     * 单次会话-流式-最简请求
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
        if (model == null) throw new IllegalArgumentException("Model must be notnull.");
        if (userMessageString == null) throw new IllegalArgumentException("User message must be notnull.");
        if (listener == null) throw new IllegalArgumentException("Listener must be notnull.");

        streamSingleChat(new ChatCompletionsRequest(model, buildSingleMessages(userMessageString), tools), listener);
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
            for (ChatCompletionsStreamResponse chunk : stream) {
                accumulator.accept(chunk);
                listener.onChunk(chunk);
            }
            return accumulator.build();
        }
    }

    /**
     * 多轮会话-非流式-单轮
     * 响应后需手动设置lastMessage
     * @param request ChatCompletions API 请求
     * @return 非流式响应
     */
    public ChatCompletionsNoStreamResponse multiChat(ChatCompletionsRequest request) {
        if (request == null) throw new IllegalArgumentException("Request must be notnull.");

        int saveIndex = messages.size();
        CompletionMessage saveLastMessage = lastMessage;
        try {
            return chat(request);
        } catch (RuntimeException e) {
            rollback(saveIndex, saveLastMessage); throw e;
        }
    }
    /**
     * 多轮会话-非流式-用户轮
     * 响应后需手动设置lastMessage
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
        CompletionMessage lastMessage = this.lastMessage;
        try {
            return multiChat(new ChatCompletionsRequest(model, buildMultiMessages(userMessageString), tools));
        } catch (RuntimeException e) {
            rollback(index, lastMessage); throw e;
        }
    }
    /**
     * 多轮会话-非流式-工具轮
     * 响应后需手动设置lastMessage
     * @param model 模型名
     * @param toolMessages 工具消息
     * @return 非流式响应
     */
    public ChatCompletionsNoStreamResponse multiChat(
            ChatCompletionsRequest.Model model,
            List<ToolMessage> toolMessages
    ) {
        if (model == null) throw new IllegalArgumentException("Model must be notnull.");

        int index = messages.size();
        CompletionMessage lastMessage = this.lastMessage;
        try {
            return multiChat(new ChatCompletionsRequest(model, buildMultiMessages(toolMessages), tools));
        } catch (RuntimeException e) {
            rollback(index, lastMessage); throw e;
        }
    }

    /**
     * 多轮会话-非流式-自动
     * 自动设置lastMessage
     * 依赖传入的监听器进行业务处理
     * @param request ChatCompletions API 请求
     * @param listener 监听器
     * @return 非流式响应
     */
    public ChatCompletionsNoStreamResponse multiChat(
            ChatCompletionsRequest request,
            ChatCompletionsListener listener
    ) {
        if (request == null) throw new IllegalArgumentException("Request must be notnull.");
        if (listener == null) throw new IllegalArgumentException("Listener must be notnull.");

        List<Message> saveMessages = new ArrayList<>(messages);
        CompletionMessage saveLastMessage = this.lastMessage;
        List<Message> saveRequestMessages = request.getMessages();
        // 进入工具调用循环：入口是用户轮
        try {
            int depth = 0;

            listener.onStart();
            buildMessages(request);
            ChatCompletionsNoStreamResponse response = multiChat(request);
            while (true) {
                ChatCompletionsResult result = ChatCompletionsResult.of(response);
                result.throwIfError();
                result.checkToolCall();

                lastMessage = result.getMessage();
                listener.onComplete(response);

                if (!result.isToolCall()) break;

                if (depth >= MAX_DEPTH) throw new IllegalStateException("Tool calls exceeded maximum depth: " + MAX_DEPTH);
                // 进入下一轮工具调用
                depth++;
                listener.onStart();
                request.setMessages(buildMultiMessages(executeTools(result.getToolCalls())));
                response = multiChat(request);
            }
            return response;
        } catch (Exception e) {
            request.setMessages(saveRequestMessages);
            rollback(saveMessages, saveLastMessage);
            listener.onError(e); throw e;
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
        if (model == null) throw new IllegalArgumentException("Model must be notnull.");
        if (userMessageString == null) throw new IllegalArgumentException("User message must be notnull.");
        if (listener == null) throw new IllegalArgumentException("Listener must be notnull.");

        int saveIndex = messages.size();
        CompletionMessage saveLastMessage = this.lastMessage;
        // 进入工具调用循环：入口是用户轮
        try {
            int depth = 0;

            listener.onStart();
            ChatCompletionsNoStreamResponse response = multiChat(model, userMessageString);
            while (true) {
                ChatCompletionsResult result = ChatCompletionsResult.of(response);
                result.throwIfError();
                result.checkToolCall();

                lastMessage = result.getMessage();
                listener.onComplete(response);

                if (!result.isToolCall()) break;

                if (depth >= MAX_DEPTH) throw new IllegalStateException("Tool calls exceeded maximum depth: " + MAX_DEPTH);
                // 进入下一轮工具调用
                depth++;
                listener.onStart();
                response = multiChat(model, executeTools(result.getToolCalls()));
            }
            return response;
        } catch (Exception e) {
            rollback(saveIndex, saveLastMessage);
            listener.onError(e); throw e;
        }
    }

    /**
     * 多轮会话-流式-单轮
     * 响应后需手动设置lastMessage
     * 返回原始流，需要调用方自行遍历流取出数据
     * @param request ChatCompletions API 请求
     * @return 流式响应流
     */
    public ChatCompletionsStream streamMultiChat(ChatCompletionsRequest request) {
        if (request == null) throw new IllegalArgumentException("Request must be notnull.");

        int index = messages.size();
        CompletionMessage lastMessage = this.lastMessage;
        try {
            return streamChat(request);
        } catch (RuntimeException e) {
            rollback(index, lastMessage); throw e;
        }
    }
    /**
     * 多轮会话-流式-用户轮
     * 响应后需手动设置lastMessage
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
        CompletionMessage lastMessage = this.lastMessage;
        try {
            return streamMultiChat(new ChatCompletionsRequest(model, buildMultiMessages(userMessageString), tools));
        } catch (RuntimeException e) {
            rollback(index, lastMessage); throw e;
        }
    }
    /**
     * 多轮会话-流式-工具轮
     * 返回原始流，需要调用方自行遍历流取出数据
     * @param model 模型名
     * @param toolMessages 工具消息
     * @return 流式响应流
     */
    public ChatCompletionsStream streamMultiChat(
            ChatCompletionsRequest.Model model,
            List<ToolMessage> toolMessages
    ) {
        if (model == null) throw new IllegalArgumentException("Model must be notnull.");

        int index = messages.size();
        CompletionMessage lastMessage = this.lastMessage;
        try {
            return streamMultiChat(new ChatCompletionsRequest(model, buildMultiMessages(toolMessages), tools));
        } catch (RuntimeException e) {
            rollback(index, lastMessage); throw e;
        }
    }

    /**
     * 多轮会话-流式-自动
     * 自动设置lastMessage，自动处理流异常回滚
     * 依赖传入的监听器进行业务处理
     * @param request ChatCompletions API 请求
     * @param listener 监听器
     */
    public void streamMultiChat(
            ChatCompletionsRequest request,
            ChatCompletionsStreamListener listener
    ) {
        if (request == null) throw new IllegalArgumentException("Request must be notnull.");
        if (listener == null) throw new IllegalArgumentException("Listener must be notnull.");

        List<Message> saveMessages = new ArrayList<>(messages);
        CompletionMessage saveLastMessage = this.lastMessage;
        List<Message> saveRequestMessages = request.getMessages();
        try {
            int depth = 0;

            listener.onStart();
            buildMessages(request);
            ChatCompletionsStream stream = streamMultiChat(request);
            // 进入流解析循环：入口是用户轮
            while (true) {
                ChatCompletionsNoStreamResponse response = consumeStream(stream, listener);
                ChatCompletionsResult result = ChatCompletionsResult.of(response);
                result.throwIfError();
                result.checkToolCall();

                this.lastMessage = result.getMessage();
                listener.onComplete(response);

                if (!result.isToolCall()) break;

                if (depth >= MAX_DEPTH) throw new IllegalStateException("Tool calls exceeded maximum depth: " + MAX_DEPTH);
                // 进入下一轮工具调用
                depth++;

                listener.onStart();
                request.setMessages(buildMultiMessages(executeTools(result.getToolCalls())));
                stream = streamMultiChat(request);
            }
        } catch (Exception e) {
            request.setMessages(saveRequestMessages);
            rollback(saveMessages, saveLastMessage);
            listener.onError(e); throw e;
        }
    }
    /**
     * 多轮会话-流式-自动
     * 自动设置lastMessage，自动处理流异常回滚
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
        if (model == null) throw new IllegalArgumentException("Model must be notnull.");
        if (userMessageString == null) throw new IllegalArgumentException("User message must be notnull.");
        if (listener == null) throw new IllegalArgumentException("Listener must be notnull.");

        int saveIndex = messages.size();
        CompletionMessage saveLastMessage = this.lastMessage;
        try {
            int depth = 0;

            listener.onStart();
            ChatCompletionsStream stream = streamMultiChat(model, userMessageString);
            // 进入流解析循环：入口是用户轮
            while (true) {
                ChatCompletionsNoStreamResponse response = consumeStream(stream, listener);
                ChatCompletionsResult result = ChatCompletionsResult.of(response);
                result.throwIfError();
                result.checkToolCall();

                this.lastMessage = result.getMessage();
                listener.onComplete(response);

                if (!result.isToolCall()) break;

                if (depth >= MAX_DEPTH) throw new IllegalStateException("Tool calls exceeded maximum depth: " + MAX_DEPTH);
                // 进入下一轮工具调用
                depth++;

                listener.onStart();
                stream = streamMultiChat(model, executeTools(result.getToolCalls()));
            }
        } catch (Exception e) {
            rollback(saveIndex, saveLastMessage);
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
    private void buildMessages(ChatCompletionsRequest request) {
        List<Message> source = request.getMessages();
        if (source == null || source.isEmpty()) {
            throw new IllegalArgumentException("Request messages must not be null or empty.");
        }
        messages.clear();
        messages.addAll(new ArrayList<>(source));
        lastMessage = null;
    }

    private void initSystemMessage() {
        if (messages.isEmpty()) {
            if (systemMessage != null) messages.add(systemMessage);
        }
    }
    private List<Message> mergeUserCycle(String userMessageString) {
        if (lastMessage != null && lastMessage.getToolCalls() != null && !lastMessage.getToolCalls().isEmpty())
            throw new IllegalStateException("Can't merge user message with uncomfortable tool calls.");
        commitLastMessage();

        List<Message> requestMessages = new ArrayList<>(messages.size() + 2);
        requestMessages.addAll(messages);
        if (latestReminderMessage != null) requestMessages.add(latestReminderMessage);

        Message userMessage = new UserMessage(userMessageString);
        requestMessages.add(userMessage);
        messages.add(userMessage);

        return requestMessages;
    }
    private List<Message> mergeToolCycle(List<ToolMessage> toolMessages) {
        checkToolCallResults(toolMessages);
        commitLastMessage();

        if (toolMessages != null) messages.addAll(toolMessages);
        return new ArrayList<>(messages);
    }
    private void commitLastMessage() {
        if (lastMessage == null) return;
        messages.add(lastMessage.cloneTo(AssistantMessage.class));
        lastMessage = null;
    }
    private void checkToolCallResults(List<ToolMessage> toolMessages) {
        if (lastMessage == null) {
            throw new IllegalArgumentException("Last message must be notnull.");
        }
        if (toolMessages == null || toolMessages.isEmpty()) {
            throw new IllegalArgumentException("Tool messages must not be null or empty.");
        }

        List<ModelToolCall> toolCalls = lastMessage.getToolCalls();
        if (toolCalls == null || toolCalls.isEmpty()) {
            throw new IllegalArgumentException("Last message has no tool calls.");
        }

        Set<String> expectedIds = new HashSet<>();
        for (ModelToolCall toolCall : toolCalls) {
            if (toolCall == null) {
                throw new IllegalArgumentException("Tool call must be notnull.");
            }
            String id = toolCall.getId();
            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException("Tool call id must not be null or blank.");
            }
            if (!expectedIds.add(id)) {
                throw new IllegalArgumentException("Duplicate tool call id: " + id);
            }
        }

        Set<String> actualIds = new HashSet<>();
        for (ToolMessage toolMessage : toolMessages) {
            if (toolMessage == null) {
                throw new IllegalArgumentException("Tool message must be notnull.");
            }
            String id = toolMessage.getToolCallId();
            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException("Tool message id must be not null or blank.");
            }
            if (!actualIds.add(id)) {
                throw new IllegalArgumentException("Duplicate tool message id: " + id);
            }
            if (!expectedIds.contains(id)) {
                throw new IllegalArgumentException("Unexpected tool message id: " + id);
            }
            if (toolMessage.getContent() == null) {
                throw new IllegalArgumentException("Tool message content must be notnull: " + id);
            }
        }

        if (!actualIds.equals(expectedIds)) {
            throw new IllegalArgumentException(
                    "Tool messages do not match tool calls: expected=" + expectedIds + ", actual=" + actualIds
            );
        }
    }

    private void rollback(List<Message> messages, CompletionMessage lastMessage) {
        this.messages.clear();
        this.messages.addAll(messages);
        this.lastMessage = lastMessage;
    }
    private void rollback(int index, CompletionMessage lastMessage) {
        while (messages.size() > index) {
            messages.remove(messages.size() - 1);
        }
        this.lastMessage = lastMessage;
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
        return Collections.unmodifiableList(messages);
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
        if (!messages.isEmpty()) {
            // 传入null，认为是删去系统消息：原有则删，没有则不操作
            if (systemMessage == null) {
                if (messages.get(0) instanceof SystemMessage) messages.remove(0);
            }
            // 新的系统消息：原有则改，没有则增
            else {
                if (messages.get(0) instanceof SystemMessage) messages.set(0, systemMessage);
                else messages.add(0, systemMessage);
            }
        }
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
