package com.duskrainfall.deepseekadapter.response;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;
import com.duskrainfall.deepseekadapter.chatcompletions.choice.Choice;

import java.util.List;

/**
 * 上下文补全API响应（非流式）
 */
public class ChatCompletionsNoStreamResponse extends ChatCompletionsResponse {

    /**
     * 模型生成的 completion 的选择列表
     */
    @FieldStatus(required = true)
    private List<Choice> choices;

    public List<Choice> getChoices() {
        return choices;
    }
    public void setChoices(List<Choice> choices) {
        this.choices = choices;
    }
}
