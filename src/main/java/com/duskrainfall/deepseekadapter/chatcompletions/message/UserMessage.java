package com.duskrainfall.deepseekadapter.chatcompletions.message;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;
import com.duskrainfall.deepseekadapter.chatcompletions.message.content.ContentPart;
import com.duskrainfall.deepseekadapter.union.StringOrArray;
import org.jetbrains.annotations.Nullable;

/**
 * user消息
 */
public class UserMessage extends Message {
    private static final int MIN_CONTENT_LENGTH = 1;
    /**
     * 消息内容
     * 可以是字符串，也可以是内容块数组（可携带图片）
     */
    @FieldStatus(required = true)
    private StringOrArray<ContentPart> content;
    /**
     * 区分相同角色的参与者
     */
    @FieldStatus
    @Nullable
    private String name;

    public UserMessage() {
        super(Role.USER);
    }
    public UserMessage(String content) {
        super(Role.USER);
        setContent(content);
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

    @Nullable
    public String getName() {
        return name;
    }
    public void setName(@Nullable String name) {
        this.name = name;
    }
}
