package com.duskrainfall.deepseekadapter.chatcompletions.message;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;
import com.duskrainfall.deepseekadapter.utils.ReflectHelper;
import com.fasterxml.jackson.annotation.JsonValue;

import java.lang.reflect.*;
import java.util.Map;
import java.util.Objects;

/**
 * 对话消息基类
 */
public abstract class Message {
    /**
     * 消息类型
     */
    public enum Role {
        SYSTEM("system"),
        USER("user"),
        ASSISTANT("assistant"),
        TOOL("tool"),
        LATEST_REMINDER("latest_reminder");

        private final String value;
        Role(String value) {
            this.value = value;
        }
        @JsonValue
        public String getValue() {
            return value;
        }
    }

    @FieldStatus(required = true)
    private final Role role;

    public Message(Role role) {
        this.role = role;
    }

    /**
     * 将Message子类进行克隆
     * 按类型和字段名进行严格匹配
     * 只有role一致才能成功
     * @param clazz 目标类
     * @return Message
     */
    public <T extends Message> T cloneTo(Class<T> clazz) {
        Objects.requireNonNull(clazz);

        // 尝试将target初始化为T类
        T target;
        try {
            Constructor<T> constructor = clazz.getDeclaredConstructor();
            constructor.setAccessible(true);
            target = constructor.newInstance();
        } catch (NoSuchMethodException e) {
            throw new RuntimeException("Failed to get constructor for " + clazz.getName(), e);
        } catch (InvocationTargetException | InstantiationException | IllegalAccessException e) {
            throw new RuntimeException("Failed to instantiate " + clazz.getName(), e);
        }

        // role 必须一致，防止跨角色误克隆
        if (target.getRole() != this.role) {
            throw new IllegalArgumentException("Role mismatch: " + this.role + " -> " + target.getRole());
        }

        // 收集T类的字段名-字段映射
        Map<String, Field> targetFields = ReflectHelper.collectCurrentFields(clazz);

        // 遍历本类字段开始匹配
        for (Field sourceField : this.getClass().getDeclaredFields()) {
            int modifiers = sourceField.getModifiers();
            // 跳过静态和常量
            if (Modifier.isStatic(modifiers) || Modifier.isFinal(modifiers)) continue;

            Field targetField = targetFields.get(sourceField.getName());
            // 字段名匹配，失败则静默跳过
            if (targetField == null) continue;
            // 使用完整类型对比（含泛型）
            Type sourceFieldType = sourceField.getGenericType();
            Type targetFieldType = targetField.getGenericType();
            // 类型匹配，失败则直接抛出
            if (!sourceFieldType.equals(targetFieldType)) {
                throw new IllegalArgumentException("Field type mismatch on field: "
                        + sourceField.getName() + " vs " + targetField.getName() + ": "
                        + sourceFieldType + " vs " + targetFieldType);
            }

            // 拷贝字段
            try {
                sourceField.setAccessible(true);
                targetField.setAccessible(true);

                // 浅拷贝，引用直传
                targetField.set(target, sourceField.get(this));
            } catch (IllegalAccessException e) {
                throw new RuntimeException("Failed to copy field: " + sourceField.getName(), e);
            }
        }

        return target;
    }

    public Role getRole() {
        return role;
    }
}
