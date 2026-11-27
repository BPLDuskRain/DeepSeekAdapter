package com.duskrainfall.deepseekadapter.toolcall;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;
import com.duskrainfall.deepseekadapter.function.ModelCalledFunction;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 模型生成的tool调用
 */
public class ModelToolCall {
    /**
     * tool 的类型
     * 目前仅支持 function
     */
    public enum Type {
        FUNCTION("function");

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
     * tool 调用的 ID
     */
    @FieldStatus(required = true)
    private String id;

    @FieldStatus(required = true)
    private Type type;
    /**
     * 模型调用的 function
     */
    @FieldStatus(required = true)
    private ModelCalledFunction function;

    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }

    public Type getType() {
        return type;
    }
    public void setType(Type type) {
        this.type = type;
    }

    public ModelCalledFunction getFunction() {
        return function;
    }
    public void setFunction(ModelCalledFunction function) {
        this.function = function;
    }
}
