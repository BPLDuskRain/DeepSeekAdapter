package com.duskrainfall.deepseekadapter.chatcompletions.tool;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 工具调用基类
 */
public abstract class Tool {
    /**
     * 工具类型
     */
    public enum Type {
        FUNCTION("function"),
        DEEPSEEK_WEB_SEARCH("deepseek_web_search"),
        DEEPSEEK_READ_URL("deepseek_read_url");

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

    public Tool(Type type) {
        this.type = type;
    }

    public Type getType() {
        return type;
    }
}
