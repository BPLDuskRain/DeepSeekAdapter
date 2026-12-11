package com.duskrainfall.deepseekadapter.utils;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 反射工具类
 */
public final class ReflectHelper {

    private ReflectHelper() {}

    public static final int MAX_DEPTH = 8;

    /**
     * 收集对象的字段名-字段映射，不扫描基类
     * @return 字段名和字段的映射
     */
    public static Map<String, Field> collectCurrentFields(Class<?> clazz) {
        Map<String, Field> fields = new LinkedHashMap<>();
        // 扫描该类字段并入表
        for (Field field : clazz.getDeclaredFields()) {
            // 排除静态字段
            if (!Modifier.isStatic(field.getModifiers())) {
                fields.put(field.getName(), field);
            }
        }
        return fields;
    }

    /**
     * 收集对象的字段名-字段映射，扫描基类
     * @return 字段名和字段的映射
     */
    public static Map<String, Field> collectAllFields(Class<?> clazz) {
        Map<String, Field> fields = new LinkedHashMap<>();
        for (Class<?> c = clazz; c != null; c = c.getSuperclass()) {
            // 扫描该类字段并入表
            for (Field field : c.getDeclaredFields()) {
                // 排除静态字段
                if (!Modifier.isStatic(field.getModifiers())) {
                    // 先扫子类，基类字段被隐藏
                    fields.putIfAbsent(field.getName(), field);
                }
            }
        }
        return fields;
    }

    /**
     * 获取一个Java Type的Class对象
     * @param type Java Type
     * @return 原始类型的Class对象
     */
    public static Class<?> rawClassOf(Type type) {
        // 递归出口：具体class
        if (type instanceof Class<?> clazz) return clazz;
        // 泛型：获取原始类型
        if (type instanceof ParameterizedType parameterizedType) {
            return rawClassOf(parameterizedType.getRawType());
        }
        // 泛型数组T[]：制造一个空数组获取具体数组类型
        if (type instanceof GenericArrayType genericArrayType) {
            return Array.newInstance(
                    rawClassOf(genericArrayType.getGenericComponentType()),
                    0
            ).getClass();
        }
        // 通配符？：选择上界基类型接收
        if (type instanceof WildcardType wildcardType) {
            Type[] bounds = wildcardType.getUpperBounds();
            return bounds.length == 0 ? Object.class : rawClassOf(bounds[0]);
        }
        // 类型变量T：选择上界基类型接收
        if (type instanceof TypeVariable<?> typeVariable) {
            Type[] bounds = typeVariable.getBounds();
            return bounds.length == 0 ? Object.class : rawClassOf(bounds[0]);
        }
        return Object.class;
    }

    /**
     * 获取广义数组的元素类型
     * @param type Java Type
     * @return 元素类型
     */
    public static Type itemTypeOf(Type type) {
        return itemTypeOf(type, rawClassOf(type));
    }
    /**
     * 获取广义数组的元素类型
     * @param type Java Type
     * @param rawClass 该Type的原始类型
     * @return 元素类型
     */
    public static Type itemTypeOf(Type type, @Nullable Class<?> rawClass) {
        if (rawClass == null) return itemTypeOf(type);
        // 泛型数组：获取带泛型信息的Type
        if (type instanceof GenericArrayType genericArrayType) {
            return genericArrayType.getGenericComponentType();
        }
        // 数组：直接获取
        if (rawClass.isArray()) {
            return rawClass.getComponentType();
        }
        // 泛型集合：获取元素（对Map默认取key）
        if (type instanceof ParameterizedType parameterizedType) {
            return parameterizedType.getActualTypeArguments()[0];
        }

        return Object.class;
    }

    /**
     * 获取枚举类列表
     * @param enumClass 枚举类
     * @param method 注解方法
     * @return Object列表
     */
    public static List<Object> enumValuesOf(Class<?> enumClass, @Nullable Method method) {
        Object[] constants = enumClass.getEnumConstants();
        if (constants == null || constants.length == 0) return null;

        List<Object> values = new ArrayList<>(constants.length);
        for (Object constant : constants) {
            Object value = null;
            // 有注解方法
            if (method != null) {
                try {
                    method.setAccessible(true);
                    value = method.invoke(constant);
                } catch (ReflectiveOperationException e) {
                    throw new IllegalArgumentException(
                            "反射调用枚举 @JsonValue 方法失败："
                                    + enumClass.getName() + "#" + method.getName(), e
                    );
                }
            }
            // 无注解方法，取 @JsonProperty 还没有就取 name()
            else {
                String name = ((Enum<?>) constant).name();
                try {
                    Field field = enumClass.getDeclaredField(name);
                    JsonProperty explicit = field.getAnnotation(JsonProperty.class);
                    value = explicit != null && !explicit.value().isEmpty() ? explicit.value() : name;
                } catch (NoSuchFieldException e) {
                    throw new RuntimeException(e);
                }
            }
            values.add(value);
        }
        return values;
    }
}
