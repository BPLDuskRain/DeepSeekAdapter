package com.duskrainfall.deepseekadapter.union;

/**
 * Union {String | T[]}
 * @param <T>
 */
public final class StringOrArray<T> {
    private final Object value;

    private StringOrArray(Object value) {
        this.value = value;
    }

    public static <T> StringOrArray<T> of(String value) {
        return new StringOrArray<>(value);
    }
    // 注意基本类型数组不匹配Object[]，需要装箱后传入
    public static <T> StringOrArray<T> of(T[] value) {
        return new StringOrArray<>(value);
    }

    public Object getValue() {
        return value;
    }
}
