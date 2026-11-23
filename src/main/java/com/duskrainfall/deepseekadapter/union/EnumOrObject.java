package com.duskrainfall.deepseekadapter.union;

/**
 * Union {Enum | Object}
 */
public final class EnumOrObject {
    private final Object value;

    private EnumOrObject(Object value) {
        this.value = value;
    }

    // 明确重载Enum<E>要求枚举类型
    public static<E extends Enum<E>> EnumOrObject of(E e) {
        return new EnumOrObject(e);
    }
    public static EnumOrObject of(Object value) {
        return new EnumOrObject(value);
    }

    public Object getValue() {
        return value;
    }
}
