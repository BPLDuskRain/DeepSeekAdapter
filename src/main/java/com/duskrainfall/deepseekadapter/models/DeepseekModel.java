package com.duskrainfall.deepseekadapter.models;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;

/**
 * Deepseek版本的模型元数据
 */
public class DeepseekModel extends Model {
    /**
     * 开启思考模式时可用的推理强度（effort）档位
     */
    public static class Effort {
        /**
         * 开启思考模式时模型支持的推理强度档位，按建议的展示顺序排列
         * 即 reasoning_effort 参数可接受的取值，不含none
         */
        @FieldStatus(required = true)
        private String[] supportedLevels;
        /**
         * 开启思考模式且请求未指定推理强度时，服务端使用的默认档位
         */
        @FieldStatus
        private String defaultLevel;

        public String[] getSupportedLevels() {
            return supportedLevels;
        }
        public void setSupportedLevels(String[] supportedLevels) {
            this.supportedLevels = supportedLevels;
        }

        public String getDefaultLevel() {
            return defaultLevel;
        }
        public void setDefaultLevel(String defaultLevel) {
            this.defaultLevel = defaultLevel;
        }
    }

    /**
     * 模型的展示名称，供模型选择器和模型发现工具使用
     */
    @FieldStatus
    private String name;
    /**
     * 上下文窗口的 token 总容量，输入与输出 token 合计
     */
    @FieldStatus
    private Integer contextWindow;
    /**
     * 服务端允许单次响应输出的 token 数的上限，即 max_tokens 可接受的最大值
     */
    @FieldStatus
    private Integer maxOutputTokens;
    /**
     * 模型接受的输入类型
     */
    @FieldStatus
    private String[] inputModalities;
    /**
     * 模型生成的输出类型
     */
    @FieldStatus
    private String[] outputModalities;
    /**
     * 开启思考模式时可用的推理强度（effort）档位
     */
    @FieldStatus
    private Effort effort;

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public Integer getContextWindow() {
        return contextWindow;
    }
    public void setContextWindow(Integer contextWindow) {
        this.contextWindow = contextWindow;
    }

    public Integer getMaxOutputTokens() {
        return maxOutputTokens;
    }
    public void setMaxOutputTokens(Integer maxOutputTokens) {
        this.maxOutputTokens = maxOutputTokens;
    }

    public String[] getInputModalities() {
        return inputModalities;
    }
    public void setInputModalities(String[] inputModalities) {
        this.inputModalities = inputModalities;
    }

    public String[] getOutputModalities() {
        return outputModalities;
    }
    public void setOutputModalities(String[] outputModalities) {
        this.outputModalities = outputModalities;
    }

    public Effort getEffort() {
        return effort;
    }
    public void setEffort(Effort effort) {
        this.effort = effort;
    }
}
