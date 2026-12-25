package com.duskrainfall.deepseekadapter.chatcompletions.tool;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;
import com.duskrainfall.deepseekadapter.chatcompletions.function.Function;

/**
 * function工具
 */
public class FunctionTool extends Tool {
    /**
     * 要调用的函数描述
     */
    @FieldStatus(required = true)
    private Function function;

    public FunctionTool() {
        super(Type.FUNCTION);
    }

    public Function getFunction() {
        return function;
    }
    public void setFunction(Function function) {
        this.function = function;
    }
}
