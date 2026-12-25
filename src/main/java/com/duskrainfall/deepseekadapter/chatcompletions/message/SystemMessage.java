package com.duskrainfall.deepseekadapter.chatcompletions.message;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;
import org.jetbrains.annotations.Nullable;

/**
 * system消息
 */
public class SystemMessage extends Message {
    /**
     * 消息内容
     */
    @FieldStatus(required = true)
    private String content;

    /**
     * 区分相同角色的参与者
     */
    @FieldStatus
    @Nullable
    private String name;

    public SystemMessage() {
        super(Role.SYSTEM);
    }

    public SystemMessage(String content) {
        super(Role.SYSTEM);
        setContent(content);
    }

    public String getContent() {
        return content;
    }
    public void setContent(String content) {
        this.content = content;
    }

    @Nullable
    public String getName() {
        return name;
    }
    public void setName(@Nullable String name) {
        this.name = name;
    }
}
