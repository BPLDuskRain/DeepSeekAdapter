package com.duskrainfall.deepseekadapter.utils;

import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.PropertyNamingStrategy;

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

    private ArgumentTransformer() {}

    public static String toJsonName(String javaName) {
        return STRATEGY.transform(javaName);
    }
}
