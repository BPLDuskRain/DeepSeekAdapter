package com.duskrainfall.deepseekadapter.response;

import org.jetbrains.annotations.Nullable;

/**
 * token 对数概率信息
 */
public class Logprob {
    /**
     * 输出的token
     */
    private String token;
    /**
     * 该 token 的对数概率
     * -9999.0 代表该 token 的输出概率极小
     */
    private Double logprob;
    /**
     * 一个包含该 token UTF-8 字节表示的整数列表
     * 如果 token 没有对应的字节表示，则该值为 null
     */
    @Nullable
    private Integer[] bytes;

    public String getToken() {
        return token;
    }
    public void setToken(String token) {
        this.token = token;
    }

    public Double getLogprob() {
        return logprob;
    }
    public void setLogprob(Double logprob) {
        this.logprob = logprob;
    }

    @Nullable
    public Integer[] getBytes() {
        return bytes;
    }
    public void setBytes(@Nullable Integer[] bytes) {
        this.bytes = bytes;
    }
}
