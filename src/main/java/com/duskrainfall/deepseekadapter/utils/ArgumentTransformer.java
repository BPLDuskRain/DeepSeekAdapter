package com.duskrainfall.deepseekadapter.utils;

import com.duskrainfall.deepseekadapter.annotation.ToolParam;
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonInclude;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.json.JsonMapper;

import java.lang.reflect.Parameter;
import java.util.Map;

/**
 * 规定参数转换器
 */
public final class ArgumentTransformer {

    static class Strategy extends PropertyNamingStrategies.LowerCamelCaseStrategy {
        public String transform(String name) {
            return super.translate(name);
        }
    }

    private static final Strategy STRATEGY = new Strategy();

    private static final JsonMapper ARGUMENT_MAPPER = JsonMapper.builder()
            .propertyNamingStrategy(STRATEGY)
            // 不序列化null
            .changeDefaultPropertyInclusion(include -> include.withValueInclusion(JsonInclude.Include.NON_NULL))
            // 与 JSONSchema 的字段扫描保持一致：私有字段也可反序列化
            .changeDefaultVisibility(v -> v.withFieldVisibility(JsonAutoDetect.Visibility.ANY))
            .build();

    private ArgumentTransformer() {}

    public static String toJsonName(String javaName) {
        return STRATEGY.transform(javaName);
    }

    public static String toJSON(Object object) {
        if (object == null) return "null";
        if (object instanceof String) return (String) object;
        return ARGUMENT_MAPPER.writeValueAsString(object);
    }

    public static Object[] toArgs(String json, Parameter[] params) {
        Map<String, Object> paramMap = ARGUMENT_MAPPER.readValue(json,
                new TypeReference<Map<String, Object>>() {});

        Object[] args = new Object[params.length];
        for (int i = 0; i < params.length; i++) {
            ToolParam annotation = params[i].getAnnotation(ToolParam.class);
            if (annotation == null)
                throw new IllegalArgumentException("Parameter " + params[i].getName() + " must have a ToolParam annotation");

            String paramName = ArgumentTransformer.toJsonName(params[i].getName());
            Object value = paramMap.get(paramName);
            if (annotation.required() && value == null)
                throw new IllegalArgumentException("Parameter " + params[i].getName() + " is required");

            args[i] = ARGUMENT_MAPPER.convertValue(value,
                    ARGUMENT_MAPPER.getTypeFactory().constructType(params[i].getParameterizedType()));
        }
        return args;
    }
}
