package com.duskrainfall.deepseekadapter.function;

@FunctionalInterface
public interface JavaFunction {
    Object apply(Object... args) throws Exception;
}
