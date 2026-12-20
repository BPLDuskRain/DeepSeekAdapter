package com.duskrainfall.deepseekadapter.api.streamlistener;

import com.duskrainfall.deepseekadapter.response.ChatCompletionsNoStreamResponse;
import com.duskrainfall.deepseekadapter.response.ChatCompletionsStreamResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * 组合监听器，用于同时使用多个逻辑并行监听器
 */
public class CompositeStreamListener implements ChatCompletionsStreamListener {

    private final List<ChatCompletionsStreamListener> listeners = new ArrayList<>();

    public CompositeStreamListener addListener(ChatCompletionsStreamListener listener) {
        listeners.add(listener);
        return this;
    }

    @Override
    public void onStart() {
        listeners.forEach(ChatCompletionsStreamListener::onStart);
    }

    @Override
    public void onChunk(ChatCompletionsStreamResponse chunk) {
        listeners.forEach(listener -> listener.onChunk(chunk));
    }

    @Override
    public void onComplete(ChatCompletionsNoStreamResponse response) {
        listeners.forEach(listener -> listener.onComplete(response));
    }

    @Override
    public void onError(Exception e) {
        listeners.forEach(listener -> listener.onError(e));
    }
}
