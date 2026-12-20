package com.duskrainfall.deepseekadapter.api.streamlistener;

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

    /**
     * 开始监听：进行初始化
     */
    @Override
    public void onStart() {
        reasoning = true;
        out.println("===Starting...===");
    }

    /**
     * 进行监听：处理流片段
     * @param chunk 流片段
     */
    @Override
    public void onChunk(ChatCompletionsStreamResponse chunk) {
        ChatCompletionsResult result = ChatCompletionsResult.of(chunk);

        String error = result.getError();
        if (error != null) {
            out.println(error); return;
        }

        if (reasoning) {
            String reasoningContent = result.getReasoningContent();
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
            String content = result.getContent();
            if (content != null) {
                out.print(content);
            }
            else {
                contenting = false;
                out.println();
            }
        }

        Long totalTokens = result.getTotalTokens();
        if (totalTokens != null) {
            out.println("\n---Total tokens: " + totalTokens + "---");
        }
    }

    /**
     * 完成监听：进行响应处理
     * @param response 响应
     */
    @Override
    public void onComplete(ChatCompletionsNoStreamResponse response) {
        out.println("===Completed.===");
    }

    /**
     * 监听异常：进行错误处理
     * @param e 异常
     */
    @Override
    public void onError(Exception e) {
        out.println("响应异常：" + e);
    }
}
