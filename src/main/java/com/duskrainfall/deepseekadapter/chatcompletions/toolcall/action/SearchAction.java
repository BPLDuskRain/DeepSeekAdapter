package com.duskrainfall.deepseekadapter.chatcompletions.toolcall.action;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;

import java.util.List;

/**
 * 搜索行为参数
 */
public class SearchAction extends Action{
    /**
     * 搜索词组
     */
    @FieldStatus(required = true)
    private List<String> queries;

    public SearchAction() {
        super(Type.SEARCH);
    }

    public List<String> getQueries() {
        return queries;
    }
    public void setQueries(List<String> queries) {
        this.queries = queries;
    }
}
