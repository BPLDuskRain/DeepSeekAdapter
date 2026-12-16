package com.duskrainfall.deepseekadapter.utils;

@FunctionalInterface
public interface JavaFunction {
    Object apply(Object... args) throws Exception;
}
