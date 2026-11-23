package com.duskrainfall.deepseekadapter.toolcall.action;

/**
 * 打开页面行为参数
 */
public class OpenPageAction extends Action{
    /**
     * 页面地址
     */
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
