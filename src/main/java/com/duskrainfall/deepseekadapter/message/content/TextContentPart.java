package com.duskrainfall.deepseekadapter.message.content;

/**
 * 文本内容块
 */
public class TextContentPart extends ContentPart {
    /**
     * 文本内容
     */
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
