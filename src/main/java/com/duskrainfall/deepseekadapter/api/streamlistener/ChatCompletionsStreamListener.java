package com.duskrainfall.deepseekadapter.api.streamlistener;

import com.duskrainfall.deepseekadapter.response.ChatCompletionsNoStreamResponse;
import com.duskrainfall.deepseekadapter.response.ChatCompletionsStreamResponse;

/**
 * 用于处理流式响应
 */
public interface ChatCompletionsStreamListener {

    default void onStart() {}

    default void onChunk(ChatCompletionsStreamResponse chunk) {}

    default void onComplete(ChatCompletionsNoStreamResponse response) {}

    default void onError(Exception e) {}
}
