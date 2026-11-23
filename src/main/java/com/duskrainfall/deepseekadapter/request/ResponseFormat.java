package com.duskrainfall.deepseekadapter.request;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 指定模型必须输出的格式。省略或 null 时使用普通文本
 */
public class ResponseFormat {
    /**
     * 选择普通文本或JSON模式
     */
    public enum Type {
        TEXT("text"),
        JSON_OBJECT("json_object");
        
        private final String value;
        Type(String value) {
            this.value = value;
        }
        @JsonValue
        public String getValue() {
            return value;
        }
    }

    private Type type;

    public Type getType() {
        return type;
    }
    public void setType(Type type) {
        this.type = type;
    }
}
