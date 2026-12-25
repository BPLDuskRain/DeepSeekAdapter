package com.duskrainfall.deepseekadapter.chatcompletions.toolcall;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;
import com.duskrainfall.deepseekadapter.chatcompletions.function.ModelCalledFunction;
import com.duskrainfall.deepseekadapter.chatcompletions.tool.Tool;

/**
 * 模型生成的tool调用
 */
public class ModelToolCall {
    /**
     * tool 调用的 ID
     */
    @FieldStatus(required = true)
    private String id;

    @FieldStatus(required = true)
    private Tool.Type type;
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

    public Tool.Type getType() {
        return type;
    }
    public void setType(Tool.Type type) {
        this.type = type;
    }

    public ModelCalledFunction getFunction() {
        return function;
    }
    public void setFunction(ModelCalledFunction function) {
        this.function = function;
    }
}
