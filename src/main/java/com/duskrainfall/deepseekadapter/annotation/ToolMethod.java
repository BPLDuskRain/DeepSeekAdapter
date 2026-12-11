package com.duskrainfall.deepseekadapter.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记方法可被模型作为 function tool 调用
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ToolMethod {
    /**
     * 工具名，必填
     * 必须符合 [a-zA-Z0-9_-]{1,128}
     */
    String name() default "";
    /**
     * 功能描述，供模型判断何时调用，必填
     */
    String description();
}
