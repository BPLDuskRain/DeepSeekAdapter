package com.duskrainfall.deepseekadapter.function;

/**
 * 模型调用的 function
 */
public class ModelCalledFunction {
    /**
     * 模型调用的 function 名
     */
    private String name;
    /**
     * 要调用的 function 的参数，由模型生成，格式为 JSON
     * 需要验证
     */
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
