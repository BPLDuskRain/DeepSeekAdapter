package com.duskrainfall.deepseekadapter.chatcompletions.message.content;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;

/**
 * 文本内容块
 */
public class TextContentPart extends ContentPart {
    /**
     * 文本内容
     */
    @FieldStatus(required = true)
    private String text;

    public TextContentPart() {
        super(Type.TEXT);
    }

    public String getText() {
        return text;
    }
    public void setText(String text) {
        this.text = text;
    }
}
