package com.duskrainfall.deepseekadapter.utils;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;

/**
 * 反射工具类
 */
public class ReflectHelper {
    /**
     * 收集对象的字段名-字段映射，不扫描基类
     * @return 字段名和字段的映射
     */
    public static Map<String, Field> collectCurrentFields(Class<?> clazz) {
        Map<String, Field> fields = new HashMap<>();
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
        Map<String, Field> fields = new HashMap<>();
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
}
