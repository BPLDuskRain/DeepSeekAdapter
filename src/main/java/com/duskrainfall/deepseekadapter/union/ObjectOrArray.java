package com.duskrainfall.deepseekadapter.union;

/**
 * Union {T | T[]}
 * @param <T>
 */
public final class ObjectOrArray<T> {
    private final Object value;

    private ObjectOrArray(Object value) {
        this.value = value;
    }

    // 注意基本类型数组会落到Object的分支
    public static <T> ObjectOrArray<T> of(T value) {
        return new ObjectOrArray<>(value);
    }
    public static <T> ObjectOrArray<T> of(T[] value) {
        return new ObjectOrArray<>(value);
    }

    public Object getValue() {
        return value;
    }
}
