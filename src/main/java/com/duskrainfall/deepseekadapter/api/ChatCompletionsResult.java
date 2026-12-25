package com.duskrainfall.deepseekadapter.api;

import com.duskrainfall.deepseekadapter.chatcompletions.choice.Choice;
import com.duskrainfall.deepseekadapter.chatcompletions.choice.StreamChoice;
import com.duskrainfall.deepseekadapter.chatcompletions.message.CompletionMessage;
import com.duskrainfall.deepseekadapter.response.ChatCompletionsNoStreamResponse;
import com.duskrainfall.deepseekadapter.response.ChatCompletionsResponse;
import com.duskrainfall.deepseekadapter.response.ChatCompletionsStreamResponse;
import com.duskrainfall.deepseekadapter.chatcompletions.toolcall.ModelToolCall;

import java.util.List;

/**
 * 挑选一部分信息显示
 */
public class ChatCompletionsResult {

    private CompletionMessage message;

    private String content;

    private String reasoningContent;

    private Long totalTokens;

    private boolean toolCall;

    private List<ModelToolCall> toolCalls;

    private String error;

    public static ChatCompletionsResult of(ChatCompletionsNoStreamResponse response) {
        ChatCompletionsResult chatCompletionsResult = new ChatCompletionsResult();
        if (response == null) {
            chatCompletionsResult.error = "Response is null.";
            return chatCompletionsResult;
        }

        ChatCompletionsResponse.Usage usage = response.getUsage();
        if (usage != null) chatCompletionsResult.totalTokens = usage.getTotalTokens();

        List<Choice> choices = response.getChoices();
        if (choices == null || choices.isEmpty()) {
            chatCompletionsResult.error = "Choices is empty.";
            return chatCompletionsResult;
        }

        Choice choice = choices.get(0);
        Choice.FinishReason finishReason = choice.getFinishReason();
        if (finishReason != null) {
            switch (finishReason) {
                case STOP -> {}
                case TOOL_CALLS -> chatCompletionsResult.toolCall = true;
                default -> chatCompletionsResult.error = "FinishReason: " + finishReason;
            }
        }
        else chatCompletionsResult.error = "FinishReason is null.";

        CompletionMessage message = choice.getMessage();
        chatCompletionsResult.message = message;
        if (message != null) {
            chatCompletionsResult.content = message.getContent();
            chatCompletionsResult.reasoningContent = message.getReasoningContent();
            chatCompletionsResult.toolCalls = message.getToolCalls();
        }
        else if (chatCompletionsResult.error == null) chatCompletionsResult.error = "Message is null.";
        return chatCompletionsResult;
    }

    public static ChatCompletionsResult of(ChatCompletionsStreamResponse chunk) {
        ChatCompletionsResult chatCompletionsResult = new ChatCompletionsResult();
        if (chunk == null) {
            chatCompletionsResult.error = "Response is null.";
            return chatCompletionsResult;
        }

        ChatCompletionsResponse.Usage usage = chunk.getUsage();
        if (usage != null) chatCompletionsResult.totalTokens = usage.getTotalTokens();

        List<StreamChoice> choices = chunk.getChoices();
        if (choices == null || choices.isEmpty()) {
            chatCompletionsResult.error = "Choices is empty.";
            return chatCompletionsResult;
        }

        StreamChoice choice = choices.get(0);
        Choice.FinishReason finishReason = choice.getFinishReason();
        if (finishReason != null) {
            switch (finishReason) {
                case STOP -> {}
                case TOOL_CALLS -> chatCompletionsResult.toolCall = true;
                default -> chatCompletionsResult.error = "FinishReason: " + finishReason;
            }
        }

        StreamChoice.Delta delta = choice.getDelta();
        if (delta != null) {
            chatCompletionsResult.content = delta.getContent();
            chatCompletionsResult.reasoningContent = delta.getReasoningContent();
        }
        else if (chatCompletionsResult.error == null) chatCompletionsResult.error = "Delta is null.";
        return chatCompletionsResult;
    }

    public void checkToolCall() {
        boolean hasToolCalls = toolCalls != null && !toolCalls.isEmpty();
        if (isToolCall() && !hasToolCalls) throw new IllegalArgumentException("Need tool calls");
        if (!isToolCall() && hasToolCalls) throw new IllegalArgumentException("Unexpected tool calls");
    }

    public void throwIfError() {
        if (error != null) throw new IllegalArgumentException(error);
    }

    public CompletionMessage getMessage() {
        return message;
    }
    public void setMessage(CompletionMessage message) {
        this.message = message;
    }

    public String getContent() {
        return content;
    }
    public void setContent(String content) {
        this.content = content;
    }

    public String getReasoningContent() {
        return reasoningContent;
    }
    public void setReasoningContent(String reasoningContent) {
        this.reasoningContent = reasoningContent;
    }

    public Long getTotalTokens() {
        return totalTokens;
    }
    public void setTotalTokens(Long totalTokens) {
        this.totalTokens = totalTokens;
    }

    public boolean isToolCall() {
        return toolCall;
    }
    public void setToolCall(boolean toolCall) {
        this.toolCall = toolCall;
    }

    public List<ModelToolCall> getToolCalls() {
        return toolCalls;
    }
    public void setToolCalls(List<ModelToolCall> toolCalls) {
        this.toolCalls = toolCalls;
    }

    public String getError() {
        return error;
    }
    public void setError(String error) {
        this.error = error;
    }

    @Override
    public String toString() {
        return "ChatCompletionsResult{" +
                "message=" + message +
                ", content='" + content + '\'' +
                ", reasoningContent='" + reasoningContent + '\'' +
                ", totalTokens=" + totalTokens +
                ", toolCall=" + toolCall +
                ", toolCalls=" + toolCalls +
                ", error='" + error + '\'' +
                '}';
    }
}
