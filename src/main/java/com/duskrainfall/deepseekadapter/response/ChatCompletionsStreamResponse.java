package com.duskrainfall.deepseekadapter.response;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;
import com.duskrainfall.deepseekadapter.chatcompletions.choice.StreamChoice;

import java.util.List;

/**
 * 上下文补全API响应（流式）
 */
public class ChatCompletionsStreamResponse extends ChatCompletionsResponse {
    /**
     * 模型生成的 completion 的选择列表
     */
    @FieldStatus(required = true)
    private List<StreamChoice> choices;

    public List<StreamChoice> getChoices() {
        return choices;
    }
    public void setChoices(List<StreamChoice> choices) {
        this.choices = choices;
    }
}
