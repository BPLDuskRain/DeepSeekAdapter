package com.duskrainfall.deepseekadapter.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 忠实描述文档字段约束
 * <p> required 必填notnull </p>
 * <p> (默认) 可不传，传notnull </p>
 * <p> required nullable 必填可null </p>
 * <p> nullable 可不传可null </p>
 *
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface FieldStatus {

    boolean required() default false;

    boolean nullable() default false;
}
