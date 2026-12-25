package com.duskrainfall.deepseekadapter.chatcompletions.toolcall.action;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;

/**
 * 打开页面行为参数
 */
public class OpenPageAction extends Action{
    /**
     * 页面地址
     */
    @FieldStatus(required = true)
    private String url;

    public OpenPageAction() {
        super(Type.OPEN_PAGE);
    }

    public String getUrl() {
        return url;
    }
    public void setUrl(String url) {
        this.url = url;
    }
}
