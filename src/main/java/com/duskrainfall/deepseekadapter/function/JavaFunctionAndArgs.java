package com.duskrainfall.deepseekadapter.function;

import com.duskrainfall.deepseekadapter.toolcall.ModelToolCall;
import com.duskrainfall.deepseekadapter.utils.JavaFunction;

import java.lang.reflect.Parameter;

/**
 * 封装函数和参数
 */
public class JavaFunctionAndArgs {

    private JavaFunction function;

    private Parameter[] params;

    private ModelToolCall call;

    private Object[] args;

    public JavaFunctionAndArgs() {}

    public JavaFunctionAndArgs(JavaFunction function, Parameter[] params) {
        this.function = function;
        this.params = params;
    }

    public JavaFunctionAndArgs(JavaFunction function, Parameter[] params, ModelToolCall call, Object[] args) {
        this.function = function;
        this.params = params;
        this.call = call;
        this.args = args;
    }

    public Object execute() throws Exception {
        return function.apply(args);
    }

    public JavaFunction getFunction() {
        return function;
    }
    public void setFunction(JavaFunction function) {
        this.function = function;
    }

    public Parameter[] getParams() {
        return params;
    }
    public void setParams(Parameter[] params) {
        this.params = params;
    }

    public ModelToolCall getCall() {
        return call;
    }
    public void setCall(ModelToolCall call) {
        this.call = call;
    }

    public Object[] getArgs() {
        return args;
    }
    public void setArgs(Object[] args) {
        this.args = args;
    }
}
