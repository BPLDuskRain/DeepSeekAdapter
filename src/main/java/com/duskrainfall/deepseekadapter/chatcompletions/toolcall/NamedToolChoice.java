package com.duskrainfall.deepseekadapter.chatcompletions.toolcall;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;
import com.duskrainfall.deepseekadapter.chatcompletions.function.CalledFunction;
import com.duskrainfall.deepseekadapter.chatcompletions.tool.Tool;

/**
 * 指定一个工具强制调用
 */
public class NamedToolChoice {
    /**
     * 工具调用类型
     */
    @FieldStatus(required = true)
    private Tool.Type type;
    /**
     * 强制模型调用特定 function
     */
    @FieldStatus(required = true)
    private CalledFunction function;

    public Tool.Type getType() {
        return type;
    }
    public void setType(Tool.Type type) {
        this.type = type;
    }

    public CalledFunction getFunction() {
        return function;
    }
    public void setFunction(CalledFunction function) {
        this.function = function;
    }
}
