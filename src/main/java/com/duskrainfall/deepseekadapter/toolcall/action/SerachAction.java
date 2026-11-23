package com.duskrainfall.deepseekadapter.toolcall.action;

import java.util.List;

/**
 * 搜索行为参数
 */
public class SerachAction extends Action{
    /**
     * 搜索词组
     */
    private List<String> queries;

    public SerachAction() {
        super(Type.SEARCH);
    }

    public List<String> getQueries() {
        return queries;
    }
    public void setQueries(List<String> queries) {
        this.queries = queries;
    }
}
