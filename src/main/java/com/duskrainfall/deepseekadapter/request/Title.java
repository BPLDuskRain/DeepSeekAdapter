package com.duskrainfall.deepseekadapter.request;

/**
 * 响应会带上的简短会话标题
 */
public class Title {
    /**
     * 是否返回会话标题
     */
    private Boolean enabled;

    public Boolean getEnabled() {
        return enabled;
    }
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }
}
