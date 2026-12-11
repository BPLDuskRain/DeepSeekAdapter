package com.duskrainfall.deepseekadapter.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.PARAMETER, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ToolParam {
    /**
     * 参数说明
     */
    String description() default "";
    /**
     * 是否必填
     */
    boolean required() default true;
}
