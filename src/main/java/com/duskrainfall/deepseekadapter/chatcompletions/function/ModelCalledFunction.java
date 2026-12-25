package com.duskrainfall.deepseekadapter.chatcompletions.function;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;

/**
 * 模型调用的 function
 */
public class ModelCalledFunction {
    /**
     * 模型调用的 function 名
     */
    @FieldStatus(required = true)
    private String name;
    /**
     * 要调用的 function 的参数，由模型生成，格式为 JSON
     * 需要验证
     */
    @FieldStatus(required = true)
    private String arguments;

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getArguments() {
        return arguments;
    }
    public void setArguments(String arguments) {
        this.arguments = arguments;
    }
}
