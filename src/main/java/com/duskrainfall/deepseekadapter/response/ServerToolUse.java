package com.duskrainfall.deepseekadapter.response;

/**
 * 使用联网工具时返回
 * 搜索与抓取的次数
 * 各项计数均为零时省略
 */
public class ServerToolUse {
    /**
     * 搜索次数，不含图片搜索
     */
    private Integer toolSearch;
    /**
     * 网页抓取次数
     */
    private Integer toolFetch;
    /**
     * 图片搜索次数
     */
    private Integer toolImageSearch;

    public Integer getToolSearch() {
        return toolSearch;
    }
    public void setToolSearch(Integer toolSearch) {
        if (toolSearch != null && toolSearch < 0) {
            throw new IllegalArgumentException("toolSearch cannot be less than 0");
        }
        this.toolSearch = toolSearch;
    }

    public Integer getToolFetch() {
        return toolFetch;
    }
    public void setToolFetch(Integer toolFetch) {
        if (toolFetch != null && toolFetch < 0) {
            throw new IllegalArgumentException("toolFetch cannot be less than 0");
        }
        this.toolFetch = toolFetch;
    }

    public Integer getToolImageSearch() {
        return toolImageSearch;
    }
    public void setToolImageSearch(Integer toolImageSearch) {
        if (toolImageSearch != null && toolImageSearch < 0) {
            throw new IllegalArgumentException("toolImageSearch cannot be less than 0");
        }
        this.toolImageSearch = toolImageSearch;
    }
}
