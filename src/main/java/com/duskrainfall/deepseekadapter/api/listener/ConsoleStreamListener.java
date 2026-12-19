package com.duskrainfall.deepseekadapter.api.listener;

import com.duskrainfall.deepseekadapter.response.ChatCompletionsNoStreamResponse;
import com.duskrainfall.deepseekadapter.response.ChatCompletionsStreamResponse;
import com.duskrainfall.deepseekadapter.api.ChatCompletionsResult;

import java.io.PrintStream;

/**
 * 示例：将响应处理到终端
 */
public class ConsoleStreamListener implements ChatCompletionsStreamListener {

    private final PrintStream out;

    private boolean reasoning = false;

    private boolean contenting = false;

    public ConsoleStreamListener() {
        this(System.out);
    }
    public ConsoleStreamListener(PrintStream out) {
        this.out = out;
    }

    @Override
    public void onStart() {
        reasoning = true;
        System.out.println("===Starting...===");
    }

    @Override
    public void onChunk(ChatCompletionsStreamResponse chunk) {
        ChatCompletionsResult chatCompletionsResult = ChatCompletionsResult.of(chunk);

        String error = chatCompletionsResult.getError();
        if (error != null) {
            out.println(error); return;
        }

        if (reasoning) {
            String reasoningContent = chatCompletionsResult.getReasoningContent();
            if (reasoningContent != null) {
                out.print(reasoningContent);
            }
            else {
                reasoning = false;
                contenting = true;
                out.println();
            }
        }

        if (contenting) {
            String content = chatCompletionsResult.getContent();
            if (content != null) {
                out.print(content);
            }
            else {
                contenting = false;
                out.println();
            }
        }

        Long totalTokens = chatCompletionsResult.getTotalTokens();
        if (totalTokens != null) {
            out.println("\n---Total tokens: " + totalTokens + "---");
        }
    }

    @Override
    public void onComplete(ChatCompletionsNoStreamResponse response) {
        out.println("===Completed.===");
    }

    @Override
    public void onError(Exception e) {
        out.println("流异常：" + e);
    }
}
