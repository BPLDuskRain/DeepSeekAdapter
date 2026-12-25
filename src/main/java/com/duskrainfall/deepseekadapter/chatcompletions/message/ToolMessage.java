package com.duskrainfall.deepseekadapter.chatcompletions.message;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;
import com.duskrainfall.deepseekadapter.chatcompletions.message.content.ContentPart;
import com.duskrainfall.deepseekadapter.union.StringOrArray;

/**
 * tool消息
 */
public class ToolMessage extends Message {
    private static final int MIN_CONTENT_LENGTH = 1;
    /**
     * 消息内容
     * 可以是字符串，也可以是内容块数组（可以携带图片）
     */
    @FieldStatus(required = true)
    private StringOrArray<ContentPart> content;
    /**
     * 此消息所响应的 tool call 的 ID
     */
    @FieldStatus(required = true)
    private String toolCallId;

    public ToolMessage() {
        super(Role.TOOL);
    }

    public ToolMessage(String toolCallId, String content) {
        this();
        this.setContent(content);
        this.toolCallId = toolCallId;
    }

    public StringOrArray<ContentPart> getContent() {
        return content;
    }
    public void setContent(String content) {
        this.content = (content == null) ? null : StringOrArray.of(content);
    }
    public void setContent(ContentPart[] content) {
        if (content != null && content.length < MIN_CONTENT_LENGTH) {
            throw new IllegalArgumentException("content length must be at least " + MIN_CONTENT_LENGTH);
        }
        this.content = (content == null) ? null : StringOrArray.of(content);
    }

    public String getToolCallId() {
        return toolCallId;
    }
    public void setToolCallId(String toolCallId) {
        this.toolCallId = toolCallId;
    }
}
