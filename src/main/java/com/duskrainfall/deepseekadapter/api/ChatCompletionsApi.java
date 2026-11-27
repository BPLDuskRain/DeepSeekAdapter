package com.duskrainfall.deepseekadapter.api;

import com.duskrainfall.deepseekadapter.httpclient.HttpSender;
import com.duskrainfall.deepseekadapter.message.LatestReminderMessage;
import com.duskrainfall.deepseekadapter.message.Message;
import com.duskrainfall.deepseekadapter.message.SystemMessage;
import com.duskrainfall.deepseekadapter.message.UserMessage;
import com.duskrainfall.deepseekadapter.request.ChatCompletionsRequest;
import com.duskrainfall.deepseekadapter.response.ChatCompletionsResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * ChatCompletions API
 */
public class ChatCompletionsApi {

    private static final String BASE_URL = "https://api.deepseek.com/chat/completions";

    private final HttpSender httpSender;

    private final List<Message> messages = new ArrayList<>();

    private SystemMessage systemMessage;

    private LatestReminderMessage latestReminderMessage;

    public ChatCompletionsApi(String apiKeyName) {
        this.httpSender = new HttpSender(BASE_URL, apiKeyName);
    }

    public ChatCompletionsResponse singleChat(ChatCompletionsRequest.Model model, String userMessageString) {
        if (model == null) throw new IllegalArgumentException("Model must be notnull.");
        if (userMessageString == null) throw new IllegalArgumentException("User message must be notnull.");

        messages.clear();
        if (systemMessage != null) messages.add(systemMessage);

        if (latestReminderMessage != null) messages.add(latestReminderMessage);
        Message userMessage = new UserMessage(userMessageString);
        messages.add(userMessage);

        return chat(new ChatCompletionsRequest(model, messages));
    }

    public ChatCompletionsResponse chat(ChatCompletionsRequest request) {
        if (request == null) throw new IllegalArgumentException("Request must be notnull.");
        return httpSender.post(request).getBodyAs(ChatCompletionsResponse.class);
    }

    public HttpSender getHttpSender() {
        return httpSender;
    }

    public List<Message> getMessages() {
        return messages;
    }

    public SystemMessage getSystemMessage() {
        return systemMessage;
    }
    public void setSystemMessage(SystemMessage systemMessage) {
        this.systemMessage = systemMessage;
    }

    public LatestReminderMessage getLatestReminderMessage() {
        return latestReminderMessage;
    }
    public void setLatestReminderMessage(LatestReminderMessage latestReminderMessage) {
        this.latestReminderMessage = latestReminderMessage;
    }
}
