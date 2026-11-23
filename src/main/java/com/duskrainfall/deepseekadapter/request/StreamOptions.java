package com.duskrainfall.deepseekadapter.request;

/**
 * 流式输出相关选项
 */
public class StreamOptions {
    /**
     * 如果设置为 true，流式返回的所有块都会包含 usage 字段
     * 其中除最后一个块外，该字段的值均为 null
     */
    private Boolean includeUsage;

    public Boolean getIncludeUsage() {
        return includeUsage;
    }
    public void setIncludeUsage(Boolean includeUsage) {
        this.includeUsage = includeUsage;
    }
}
