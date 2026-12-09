package com.duskrainfall.deepseekadapter.api;

import com.duskrainfall.deepseekadapter.httpclient.HttpResult;
import com.duskrainfall.deepseekadapter.httpclient.HttpStream;
import com.duskrainfall.deepseekadapter.response.ChatCompletionsStreamResponse;
import org.jetbrains.annotations.NotNull;

import java.util.Iterator;

/**
 * 流式返回的响应，可用迭代器取出
 */
public final class ChatCompletionsStream implements Iterable<ChatCompletionsStreamResponse>, AutoCloseable {

    private final HttpStream httpStream;

    ChatCompletionsStream(HttpStream httpStream) {
        this.httpStream = httpStream;
    }

    @NotNull
    @Override
    public Iterator<ChatCompletionsStreamResponse> iterator() {
        Iterator<HttpResult> iterator = httpStream.iterator();
        return new Iterator<>() {
            @Override
            public boolean hasNext() {
                return iterator.hasNext();
            }

            @Override
            public ChatCompletionsStreamResponse next() {
                return iterator.next().getBodyAs(ChatCompletionsStreamResponse.class);
            }
        };
    }

    @Override
    public void close() {
        httpStream.close();
    }
}
