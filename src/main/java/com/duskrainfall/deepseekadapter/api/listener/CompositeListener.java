package com.duskrainfall.deepseekadapter.api.listener;

import com.duskrainfall.deepseekadapter.response.ChatCompletionsNoStreamResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * 组合监听器，用于同时使用多个逻辑并行监听器
 */
public class CompositeListener implements ChatCompletionsListener {

    private final List<ChatCompletionsListener> listeners = new ArrayList<>();

    public CompositeListener addListener(ChatCompletionsListener listener) {
        listeners.add(listener);
        return this;
    }

    @Override
    public void onStart() {
        listeners.forEach(ChatCompletionsListener::onStart);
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
