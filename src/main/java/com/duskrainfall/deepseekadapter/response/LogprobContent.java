package com.duskrainfall.deepseekadapter.response;

import java.util.List;

/**
 * token 对数概率信息, 包含topN
 */
public class LogprobContent extends Logprob {
    /**
     * 在该输出位置上，输出概率 top N 的 token 的信息列表
     */
    private List<Logprob> topLogprobs;

    public List<Logprob> getTopLogprobs() {
        return topLogprobs;
    }
    public void setTopLogprobs(List<Logprob> topLogprobs) {
        this.topLogprobs = topLogprobs;
    }
}
