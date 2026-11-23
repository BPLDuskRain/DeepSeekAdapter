package com.duskrainfall.deepseekadapter.toolcall.action;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 行为参数基类
 */
public abstract class Action {
    /**
     * 调用类型
     */
    public enum Type {
        SEARCH("search"),
        OPEN_PAGE("open_page"),
        FIND_IN_PAGE("find_in_page"),
        READ_LINK("read_link");

        private final String value;
        Type(String value) {
            this.value = value;
        }
        @JsonValue
        public String getValue() {
            return value;
        }
    }

    private final Type type;

    public Action(Type type) {
        this.type = type;
    }

    public Type getType() {
        return type;
    }
}
