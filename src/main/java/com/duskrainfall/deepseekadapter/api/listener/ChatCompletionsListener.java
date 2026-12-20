package com.duskrainfall.deepseekadapter.api.listener;

import com.duskrainfall.deepseekadapter.response.ChatCompletionsNoStreamResponse;

/**
 * 用于处理非流式响应
 */
public interface ChatCompletionsListener {

    default void onStart() {}

    default void onComplete(ChatCompletionsNoStreamResponse response) {}

    default void onError(Exception e) {}
}
