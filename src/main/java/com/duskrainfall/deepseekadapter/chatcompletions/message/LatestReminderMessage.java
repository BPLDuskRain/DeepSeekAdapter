package com.duskrainfall.deepseekadapter.chatcompletions.message;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;

/**
 * DeepSeek 扩展
 * 与 DeepSeek 网页端一样，向模型提供当前日期、地点、平台与语言
 * 请紧挨着放在它所属的 user 消息之前
 */
public class LatestReminderMessage extends Message {
    /**
     * <date>,<weekday>,<location>,<platform>,<language>
     */
    @FieldStatus(required = true)
    private String content;

    public LatestReminderMessage() {
        super(Role.LATEST_REMINDER);
    }

    public LatestReminderMessage(String content) {
        super(Role.LATEST_REMINDER);
        setContent(content);
    }

    public String getContent() {
        return content;
    }
    public void setContent(String content) {
        this.content = content;
    }
}
