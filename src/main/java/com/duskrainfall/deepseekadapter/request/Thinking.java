package com.duskrainfall.deepseekadapter.request;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 控制思考模式与非思考模式的转换
 */
public class Thinking {
    /**
     * 如果设为 enabled，则使用思考模式
     * 如果设为 disabled，则使用非思考模式
     */
    public enum Type {
        ENABLED("enabled"),
        DISABLED("disabled");
        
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
