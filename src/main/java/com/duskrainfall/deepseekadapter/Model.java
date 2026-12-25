package com.duskrainfall.deepseekadapter;

import com.fasterxml.jackson.annotation.JsonValue;

public enum Model {
    DEEPSEEK_FLASH("deepseek-flash"),
    DEEPSEEK_V4_PRO("deepseek-v4-pro"),
    KIMI_K3("kimi-k3"),
    KIMI_K3_1_PRO("kimi-k3.1-pro"),
    KIMI_K3_1_PRO_HIGHSPEED("kimi-k3.1-pro-highspeed");

    private final String value;
    Model(String value) {
        this.value = value;
    }
    @JsonValue
    public String getValue() {
        return value;
    }
}
