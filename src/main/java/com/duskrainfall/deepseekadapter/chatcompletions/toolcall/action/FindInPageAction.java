package com.duskrainfall.deepseekadapter.chatcompletions.toolcall.action;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;

/**
 * 页内搜索行为参数
 */
public class FindInPageAction extends Action{
    /**
     * 页面地址
     */
    @FieldStatus(required = true)
    private String url;
    /**
     * 搜索模式
     */
    @FieldStatus(required = true)
    private String pattern;

    public FindInPageAction() {
        super(Type.FIND_IN_PAGE);
    }

    public String getUrl() {
        return url;
    }
    public void setUrl(String url) {
        this.url = url;
    }

    public String getPattern() {
        return pattern;
    }
    public void setPattern(String pattern) {
        this.pattern = pattern;
    }
}
