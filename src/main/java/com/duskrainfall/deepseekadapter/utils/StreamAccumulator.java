package com.duskrainfall.deepseekadapter.utils;

import com.duskrainfall.deepseekadapter.chatcompletions.choice.Choice;
import com.duskrainfall.deepseekadapter.chatcompletions.choice.StreamChoice;
import com.duskrainfall.deepseekadapter.chatcompletions.function.ModelCalledFunction;
import com.duskrainfall.deepseekadapter.chatcompletions.message.CompletionMessage;
import com.duskrainfall.deepseekadapter.chatcompletions.message.Message;
import com.duskrainfall.deepseekadapter.chatcompletions.message.content.ContentAnnotation;
import com.duskrainfall.deepseekadapter.response.ChatCompletionsNoStreamResponse;
import com.duskrainfall.deepseekadapter.response.ChatCompletionsResponse;
import com.duskrainfall.deepseekadapter.response.ChatCompletionsStreamResponse;
import com.duskrainfall.deepseekadapter.chatcompletions.tool.Tool;
import com.duskrainfall.deepseekadapter.chatcompletions.toolcall.ModelToolCall;
import com.duskrainfall.deepseekadapter.chatcompletions.toolcall.ServerToolCall;
import com.duskrainfall.deepseekadapter.chatcompletions.toolcall.StreamModelToolCall;

import java.util.*;

/**
 * 将流式响应组合为非流式响应
 */
public final class StreamAccumulator {

    private final ChatCompletionsNoStreamResponse response = new ChatCompletionsNoStreamResponse();
    private final Map<Integer, ChoiceState> choiceStates = new TreeMap<>();
    private boolean built = false;

    private static final class ChoiceState {
        private final Choice choice = new Choice();
        private final CompletionMessage message = new CompletionMessage();
        private final StringBuilder content = new StringBuilder();
        private final StringBuilder reasoning = new StringBuilder();
        private final Map<Integer, ToolCallState> toolCalls = new TreeMap<>();
        private final List<Choice.Logprobs.LogprobContent> contentLogprobs = new ArrayList<>();
        private final List<Choice.Logprobs.LogprobContent> reasoningLogprobs = new ArrayList<>();
        private boolean showLogprobs = false;

        ChoiceState(Integer index) {
            choice.setIndex(index);
        }
    }

    private static final class ToolCallState {
        private final ModelToolCall call = new ModelToolCall();
        private final ModelCalledFunction function = new ModelCalledFunction();
        private final StringBuilder arguments = new StringBuilder();

        ToolCallState() {
            call.setFunction(function);
        }
    }

    /**
     * 接受单个chunk
     * @param chunk 流式对象chunk
     */
    public void accept(ChatCompletionsStreamResponse chunk) {
        if (chunk == null) return;
        chunkCheck(chunk);

        ChatCompletionsResponse.Usage usage = chunk.getUsage();
        if (usage != null) response.setUsage(usage);

        List<StreamChoice> chunkChoices = chunk.getChoices();
        if (chunkChoices == null) return;

        for (StreamChoice chunkChoice : chunkChoices) {
            Integer index = chunkChoice.getIndex();
            if (index == null) continue;

            ChoiceState choiceState = this.choiceStates.computeIfAbsent(index, ChoiceState::new);

            // 构造CompletionMessage
            StreamChoice.Delta delta = chunkChoice.getDelta();
            if (delta != null) {
                Message.Role role = delta.getRole();
                if (role != null && role != Message.Role.ASSISTANT) throw new IllegalArgumentException(
                        "Inconsistent role: " + role + " instead of ASSISTANT"
                );

                String content = delta.getContent();
                if (content != null) choiceState.content.append(content);

                String reasoning = delta.getReasoningContent();
                if (reasoning != null) choiceState.reasoning.append(reasoning);

                // 组装toolCalls
                List<StreamModelToolCall> chunkToolCalls = delta.getToolCalls();
                if (chunkToolCalls != null) {
                    for (StreamModelToolCall chunkToolCall : chunkToolCalls) {
                        Integer toolCallIndex = chunkToolCall.getIndex();
                        if (toolCallIndex == null) continue;

                        ToolCallState toolCallState = choiceState.toolCalls.computeIfAbsent(
                                toolCallIndex, k -> new ToolCallState()
                        );

                        String toolCallId = toolCallState.call.getId();
                        String chunkToolCallId = chunkToolCall.getId();
                        if (toolCallId == null && chunkToolCallId != null) toolCallState.call.setId(chunkToolCallId);

                        Tool.Type toolCallType = toolCallState.call.getType();
                        Tool.Type chunkToolCallType = chunkToolCall.getType();
                        if (toolCallType == null && chunkToolCallType != null) toolCallState.call.setType(chunkToolCallType);

                        ModelCalledFunction chunkFunction = chunkToolCall.getFunction();
                        if (chunkFunction != null) {
                            String name = toolCallState.function.getName();
                            String chunkName = chunkFunction.getName();
                            if (name == null && chunkName != null) toolCallState.function.setName(chunkName);

                            String chunkArguments = chunkFunction.getArguments();
                            if (chunkArguments != null) toolCallState.arguments.append(chunkArguments);
                        }
                    }
                }

                // 下面四个字段只在最后一个chunk出现
                List<ContentAnnotation> annotations = delta.getAnnotations();
                if (annotations != null) choiceState.message.setAnnotations(annotations);

                List<ServerToolCall> serverToolCalls = delta.getServerToolCalls();
                if (serverToolCalls != null) choiceState.message.setServerToolCalls(serverToolCalls);

                String title = delta.getTitle();
                if (title != null) choiceState.message.setTitle(title);

                String refusal = delta.getRefusal();
                if (refusal != null) choiceState.message.setRefusal(refusal);
            }

            Choice.Logprobs logprobs = chunkChoice.getLogprobs();
            if (logprobs != null) {
                choiceState.showLogprobs = true;

                List<Choice.Logprobs.LogprobContent> content = logprobs.getContent();
                if (content != null) choiceState.contentLogprobs.addAll(content);

                List<Choice.Logprobs.LogprobContent> reasoning = logprobs.getReasoningContent();
                if (reasoning != null) choiceState.reasoningLogprobs.addAll(reasoning);
            }

            Choice.FinishReason finishReason = chunkChoice.getFinishReason();
            if(finishReason != null) choiceState.choice.setFinishReason(finishReason);
        }
    }

    private void chunkCheck(ChatCompletionsStreamResponse chunk) {
        if (chunk == null) return;

        String id = response.getId();
        String chunkId = chunk.getId();
        if (id == null) response.setId(chunkId);
        else if (!id.equals(chunkId)) throw new IllegalArgumentException(
                "Inconsistent chunk id: " + chunkId + " instead of " + id
        );

        Long created = response.getCreated();
        Long chunkCreated = chunk.getCreated();
        if (created == null) response.setCreated(chunkCreated);
        else if (!created.equals(chunkCreated)) throw new IllegalArgumentException(
                "Inconsistent chunk created: " + chunkCreated + " instead of " + created
        );

        String model = response.getModel();
        String chunkModel = chunk.getModel();
        if (model == null) response.setModel(chunkModel);
        else if (!model.equals(chunkModel)) throw new IllegalArgumentException(
                "Inconsistent chunk model: " + chunkModel + " instead of " + model
        );

        String systemFingerprint = response.getSystemFingerprint();
        String chunkSystemFingerprint = chunk.getSystemFingerprint();
        if (systemFingerprint == null) response.setSystemFingerprint(chunkSystemFingerprint);
        else if (!systemFingerprint.equals(chunkSystemFingerprint)) throw new IllegalArgumentException(
                "Inconsistent chunk system fingerprint: " + chunkSystemFingerprint + " instead of " + systemFingerprint
        );

        String object = ChatCompletionsResponse.STREAM_OBJECT;
        String chunkObject = chunk.getObject();
        if (!ChatCompletionsResponse.STREAM_OBJECT.equals(chunkObject)) throw new IllegalArgumentException(
                "Inconsistent chunk object: " + chunkObject + " instead of " + object
        );
    }

    /**
     * 将收到的所有的chunk组合成一个完整的ChatCompletionsNoStreamResponse
     * @return 非流式响应
     */
    public ChatCompletionsNoStreamResponse build() {
        if (built) throw new IllegalStateException("Already built");
        if (!isFinished()) throw new IllegalStateException("Stream is not finished");

        List<Choice> choices = new ArrayList<>(this.choiceStates.size());
        for (ChoiceState choiceState : choiceStates.values()) {
            // 组装message
            choiceState.message.setContent(choiceState.content.isEmpty() ? null : choiceState.content.toString());
            choiceState.message.setReasoningContent(choiceState.reasoning.isEmpty() ? null : choiceState.reasoning.toString());
            // 聚合message-toolCalls
            if (!choiceState.toolCalls.isEmpty()) {
                List<ModelToolCall> toolCalls = new ArrayList<>(choiceState.toolCalls.size());
                for (ToolCallState toolCallState : choiceState.toolCalls.values()) {
                    toolCallState.function.setArguments(toolCallState.arguments.toString());
                    toolCalls.add(toolCallState.call);
                }
                choiceState.message.setToolCalls(toolCalls);
            }
            choiceState.choice.setMessage(choiceState.message);

            // 组装logprobs
            if (choiceState.showLogprobs) {
                Choice.Logprobs logprobs = new Choice.Logprobs();
                if (!choiceState.contentLogprobs.isEmpty()) logprobs.setContent(new ArrayList<>(choiceState.contentLogprobs));
                if (!choiceState.reasoningLogprobs.isEmpty()) logprobs.setReasoningContent(new ArrayList<>(choiceState.reasoningLogprobs));
                choiceState.choice.setLogprobs(logprobs);
            }

            choices.add(choiceState.choice);
        }
        response.setChoices(choices);
        response.setObject(ChatCompletionsResponse.NO_STREAM_OBJECT);
        built = true;
        return response;
    }

    /**
     * 判断流是否结束
     * @return 结束了？
     */
    public boolean isFinished() {
        if (choiceStates.isEmpty()) return false;
        for (ChoiceState choiceState : choiceStates.values()) {
            if (choiceState.choice.getFinishReason() == null) return false;
        }
        return true;
    }
}
