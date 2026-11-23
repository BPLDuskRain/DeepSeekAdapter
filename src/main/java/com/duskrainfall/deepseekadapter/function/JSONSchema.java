package com.duskrainfall.deepseekadapter.function;

import com.fasterxml.jackson.annotation.JsonValue;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

/**
 * JSON模式类
 */
public class JSONSchema {
    public enum Type {
        OBJECT("object"),
        ARRAY("array"),
        STRING("string"),
        NUMBER("number"),
        INTEGER("integer"),
        BOOLEAN("boolean");

        private final String value;
        Type(String value) {
            this.value = value;
        }
        @JsonValue
        public String getValue() {
            return value;
        }
    }

    /**
     * 参数的数据类型
     */
    private Type type;
    /**
     * 参数的功能描述，供模型理解该参数的含义
     */
    @Nullable
    private String description;
    /**
     * type 为 object 时，描述对象的各个属性
     */
    @Nullable
    private Map<String, JSONSchema> properties;
    /**
     * type 为 object 时，声明哪些属性是必填的
     */
    @Nullable
    private List<String> required;
    /**
     * type 为 array 时，描述数组元素的 schema
     */
    @Nullable
    private JSONSchema items;

    public Type getType() {
        return type;
    }
    public void setType(Type type) {
        this.type = type;
    }

    @Nullable
    public String getDescription() {
        return description;
    }
    public void setDescription(@Nullable String description) {
        this.description = description;
    }

    @Nullable
    public Map<String, JSONSchema> getProperties() {
        return properties;
    }
    public void setProperties(@Nullable Map<String, JSONSchema> properties) {
        this.properties = properties;
    }

    @Nullable
    public List<String> getRequired() {
        return required;
    }
    public void setRequired(@Nullable List<String> required) {
        this.required = required;
    }

    @Nullable
    public JSONSchema getItems() {
        return items;
    }
    public void setItems(@Nullable JSONSchema items) {
        this.items = items;
    }
}
