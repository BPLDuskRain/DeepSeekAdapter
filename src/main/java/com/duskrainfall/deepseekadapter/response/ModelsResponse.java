package com.duskrainfall.deepseekadapter.response;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;

import java.util.List;

/**
 * 获取模型列表响应
 */
public class ModelsResponse {

    /**
     * 描述一个可通过 API 使用的模型
     */
    public static class Model {
        /**
         * 开启思考模式时可用的推理强度（effort）档位
         */
        public static class Effort {
            /**
             * 开启思考模式时模型支持的推理强度档位，按建议的展示顺序排列
             * 即 reasoning_effort 参数可接受的取值，不含none
             */
            @FieldStatus(required = true)
            private String[] supportLevels;
            /**
             * 开启思考模式且请求未指定推理强度时，服务端使用的默认档位
             */
            @FieldStatus
            private String defaultLevel;

            public String[] getSupportLevels() {
                return supportLevels;
            }
            public void setSupportLevels(String[] supportLevels) {
                this.supportLevels = supportLevels;
            }

            public String getDefaultLevel() {
                return defaultLevel;
            }
            public void setDefaultLevel(String defaultLevel) {
                this.defaultLevel = defaultLevel;
            }
        }

        /**
         * 模型的标识符，用于在 API 接口中引用该模型
         */
        @FieldStatus(required = true)
        private String id;
        /**
         * 对象的类型，其值为 model
         */
        @FieldStatus(required = true)
        private String object;
        /**
         * 拥有该模型的组织
         */
        @FieldStatus(required = true)
        private String ownedBy;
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

        public String getId() {
            return id;
        }
        public void setId(String id) {
            this.id = id;
        }

        public String getObject() {
            return object;
        }
        public void setObject(String object) {
            this.object = object;
        }

        public String getOwnedBy() {
            return ownedBy;
        }
        public void setOwnedBy(String ownedBy) {
            this.ownedBy = ownedBy;
        }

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

    /**
     * 对象类型，其值为list
     */
    @FieldStatus(required = true)
    private String object;
    /**
     * 模型对象列表
     */
    @FieldStatus(required = true)
    private List<Model> data;

    public String getObject() {
        return object;
    }
    public void setObject(String object) {
        this.object = object;
    }

    public List<Model> getData() {
        return data;
    }
    public void setData(List<Model> data) {
        this.data = data;
    }
}
