package com.duskrainfall.deepseekadapter.utils;

import com.duskrainfall.deepseekadapter.annotation.ToolMethod;
import com.duskrainfall.deepseekadapter.annotation.ToolParam;
import com.duskrainfall.deepseekadapter.chatcompletions.function.Function;
import com.duskrainfall.deepseekadapter.chatcompletions.function.JSONSchema;
import com.duskrainfall.deepseekadapter.chatcompletions.tool.FunctionTool;
import com.duskrainfall.deepseekadapter.chatcompletions.tool.Tool;

import java.lang.reflect.*;
import java.util.*;

/**
 * 反射解析：把标注了 @ToolMethod 的 Java 方法转换成 FunctionTool
 * 并自动注入工具容器
 */
public final class ToolAnalyser {

    private final FunctionContainer functionContainer;

    public ToolAnalyser(FunctionContainer functionContainer) {
        this.functionContainer = functionContainer;
    }

    /**
     * 解析对象中所有标注了 @ToolMethod 的public方法为工具
     * @param bean 工具持有对象
     * @return List<FunctionTool>
     */
    public List<Tool> addTools(Object bean) {
        return addTools(bean, new ArrayList<>());
    }
    /**
     * 解析对象中所有标注了 @ToolMethod 的public方法为工具
     * @param bean 工具持有对象
     * @param tools 工具列表
     * @return List<FunctionTool>
     */
    public List<Tool> addTools(Object bean, List<Tool> tools) {
        if (bean == null) throw new IllegalArgumentException("bean不能为空");
        if (tools == null) return addTools(bean);

        for (Method method : bean.getClass().getMethods()) {
            if (!method.isAnnotationPresent(ToolMethod.class)) continue;

            FunctionTool tool = toTool(method);
            if (functionContainer.addFunction(
                    tool, method,
                    args -> method.invoke(bean, args)
            )) {
                tools.add(tool);
            }
        }
        return tools;
    }
    /**
     * 解析类中所有标注了 @ToolMethod 的public方法为工具
     * @param clazz 工具类
     * @return List<FunctionTool>
     */
    public List<Tool> addTools(Class<?> clazz) {
        return addTools(clazz, new ArrayList<>());
    }
    /**
     * 解析类中所有标注了 @ToolMethod 的public方法为工具
     * @param clazz 工具类
     * @param tools 工具列表
     * @return List<FunctionTool>
     */
    public List<Tool> addTools(Class<?> clazz, List<Tool> tools) {
        if (clazz == null) throw new IllegalArgumentException("class不能为空");
        if (tools == null) return addTools(clazz);

        Object instance;
        try {
            instance = clazz.getDeclaredConstructor().newInstance();
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
        return addTools(instance, tools);
    }

    /**
     * 解析单个方法为工具
     * @param method 标注了 @ToolMethod 的方法
     * @return FunctionTool
     */
    public static FunctionTool toTool(Method method) {
        if (method == null) throw new IllegalArgumentException("method不能为空");

        ToolMethod meta = method.getAnnotation(ToolMethod.class);
        if (meta == null) throw new IllegalArgumentException("方法缺少 @ToolMethod 注解：" + method);

        String name = meta.name().isBlank() ? method.getName() : meta.name().trim();

        Function function = new Function();
        function.setName(name);
        function.setDescription(meta.description());
        function.setParameters(parametersOf(method));

        FunctionTool tool = new FunctionTool();
        tool.setFunction(function);
        return tool;
    }

    private static JSONSchema parametersOf(Method method) {
        Map<String, JSONSchema> properties = new LinkedHashMap<>();
        List<String> required = new ArrayList<>();

        for (Parameter parameter : method.getParameters()) {
            ToolParam meta = parameter.getAnnotation(ToolParam.class);
            if (meta == null) {
                throw new IllegalArgumentException(
                        "方法缺少 @ToolParam 注解：" + method.getName() + " -> " + parameter.getType()
                );
            }

            if (!parameter.isNamePresent()) throw new IllegalStateException(
                    "方法参数名未编译入Class文件：" + method.getName() + " -> " + parameter.getType()
            );

            // 保证对象内字段名符合JSON规范
            String jsonName = ArgumentTransformer.toJsonName(parameter.getName());
            if (properties.containsKey(jsonName)) {
                throw new IllegalArgumentException(
                        "参数名转换后冲突：" + method.getName() + " -> " + jsonName
                );
            }
            properties.put(jsonName, JSONSchema.schemaOf(
                    parameter.getParameterizedType(), meta.description()
            ));
            if (meta.required()) required.add(jsonName);
        }
        JSONSchema jsonSchema = new JSONSchema(JSONSchema.JsonType.OBJECT, null);
        jsonSchema.setProperties(properties.isEmpty() ? null : properties);
        jsonSchema.setRequired(required.isEmpty() ? null : required);
        return jsonSchema;
    }
}
