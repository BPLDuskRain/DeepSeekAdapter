package com.duskrainfall.deepseekadapter.chatcompletions.toolcall.action;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 行为参数基类
 */
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "type",
        visible = true
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = SearchAction.class, name = "search"),
        @JsonSubTypes.Type(value = OpenPageAction.class, name = "open_page"),
        @JsonSubTypes.Type(value = FindInPageAction.class, name = "find_in_page"),
        @JsonSubTypes.Type(value = ReadLinkAction.class, name = "read_link")
})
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

    @FieldStatus(required = true)
    private Type type;

    public Action(Type type) {
        this.type = type;
    }

    public Type getType() {
        return type;
    }
    public void setType(Type type) {
        this.type = type;
    }
}
