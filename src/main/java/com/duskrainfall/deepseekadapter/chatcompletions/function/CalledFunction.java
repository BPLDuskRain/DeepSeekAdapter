package com.duskrainfall.deepseekadapter.chatcompletions.function;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;

/**
 * 只有名字的轻量化function调用需求描述
 */
public class CalledFunction {
    /**
     * 要调用的 function 名称。必须由 a-z、A-Z、0-9 字符组成，或包含下划线和连字符
     * 最大长度为 128 个字符
     */
    @FieldStatus(required = true)
    private String name;

    public String getName() {
        return name;
    }
    public void setName(String name) {
        if (name == null || !name.matches("[a-zA-Z0-9_-]{1,128}")) {
            throw new IllegalArgumentException("Invalid function name: " + name);
        }
        this.name = name;
    }
}
