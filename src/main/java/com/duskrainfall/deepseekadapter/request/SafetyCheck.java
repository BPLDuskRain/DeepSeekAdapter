package com.duskrainfall.deepseekadapter.request;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 风控检查选项
 */
public class SafetyCheck {
    /**
     * level 设为 high 时开启基础风控，审核模型的输入与输出
     */
    public enum Level {
        LOW("low"),
        HIGH("high");

        private final String value;
        Level(String value) {
            this.value = value;
        }
        @JsonValue
        public String getValue() {
            return value;
        }
    }

    private Level level;

    public Level getLevel() {
        return level;
    }
    public void setLevel(Level level) {
        this.level = level;
    }
}
