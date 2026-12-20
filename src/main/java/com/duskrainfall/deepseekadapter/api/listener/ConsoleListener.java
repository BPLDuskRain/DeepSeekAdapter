package com.duskrainfall.deepseekadapter.api.listener;

import com.duskrainfall.deepseekadapter.api.ChatCompletionsResult;
import com.duskrainfall.deepseekadapter.response.ChatCompletionsNoStreamResponse;

import java.io.PrintStream;

/**
 * 示例：将响应处理到终端
 */
public class ConsoleListener implements ChatCompletionsListener {

    private final PrintStream out;

    public ConsoleListener() {
        this(System.out);
    }
    public ConsoleListener(PrintStream out) {
        this.out = out;
    }

    /**
     * 开始监听：进行初始化
     */
    @Override
    public void onStart() {
        out.println("===Starting...===");
    }

    /**
     * 完成监听：进行响应处理
     * @param response 响应
     */
    @Override
    public void onComplete(ChatCompletionsNoStreamResponse response) {
        ChatCompletionsResult result = ChatCompletionsResult.of(response);

        String error = result.getError();
        if (error != null) {
            out.println(error); return;
        }

        String reasoningContent = result.getReasoningContent();
        if (reasoningContent != null) out.println(reasoningContent);

        String content = result.getContent();
        if (content != null) out.println(content);

        Long totalTokens = result.getTotalTokens();
        if (totalTokens != null) out.println("---Total tokens: " + totalTokens + "---");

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
