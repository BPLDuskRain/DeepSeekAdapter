package com.duskrainfall.deepseekadapter.chatcompletions.toolcall.action;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;

/**
 * 阅读链接行为参数
 */
public class ReadLinkAction extends Action{
    /**
     * 链接地址
     */
    @FieldStatus(required = true)
    private String url;

    public ReadLinkAction() {
        super(Type.READ_LINK);
    }

    public String getUrl() {
        return url;
    }
    public void setUrl(String url) {
        this.url = url;
    }
}
