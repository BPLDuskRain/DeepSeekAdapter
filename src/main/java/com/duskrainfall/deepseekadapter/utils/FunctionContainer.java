package com.duskrainfall.deepseekadapter.utils;

import com.duskrainfall.deepseekadapter.chatcompletions.function.Function;
import com.duskrainfall.deepseekadapter.function.JavaFunction;
import com.duskrainfall.deepseekadapter.function.JavaFunctionAndArgs;
import com.duskrainfall.deepseekadapter.chatcompletions.tool.FunctionTool;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 持有解析好的工具参数
 */
public class FunctionContainer {

    private final Set<Method> methods = new HashSet<>();
    private final Map<String, JavaFunctionAndArgs> container = new HashMap<>();

    public JavaFunctionAndArgs getFunction(String name) {
        return container.get(name);
    }

    /**
     * 添加工具
     * @param tool 工具
     * @param method 对应方法
     * @param function 对应Java函数
     * @return 添加成功true 重复工具未添加false
     */
    public boolean addFunction(FunctionTool tool, Method method, JavaFunction function) {
        if (tool == null)
            throw new IllegalArgumentException("Tool cannot be null");
        if (function == null)
            throw new IllegalArgumentException("Function cannot be null");
        if (method == null)
            throw new IllegalArgumentException("Method cannot be null");

        Function toolFunction = tool.getFunction();
        if (toolFunction == null)
            throw new IllegalArgumentException("Tool function cannot be null");

        String name = toolFunction.getName();
        if (methods.contains(method)) return false;
        if (container.containsKey(name))
            throw new IllegalArgumentException("Method name already exists: " + name);

        methods.add(method);
        container.put(name, new JavaFunctionAndArgs(function, method.getParameters()));
        return true;
    }

    public boolean isEmpty() {
        return methods.isEmpty() && container.isEmpty();
    }

    public void clear() {
        methods.clear();
        container.clear();
    }
}
