package com.duskrainfall.deepseekadapter.chatcompletions.message.content;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 内容块基类
 */
public abstract class ContentPart {
    /**
     * 内容块类型，目前包含文本、图片URL和文件
     */
    public enum Type {
        TEXT("text"),
        IMAGE_URL("image_url"),
        FILE("file");

        private final String value;
        Type(String value) {
            this.value = value;
        }
        @JsonValue
        public String getValue() {
            return value;
        }
    }

    @FieldStatus(required = true)
    private final Type type;

    public ContentPart(Type type) {
        this.type = type;
    }

    public Type getType() {
        return type;
    }
}
