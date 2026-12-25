package com.duskrainfall.deepseekadapter.response;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;
import com.duskrainfall.deepseekadapter.models.Model;

import java.util.List;

/**
 * 获取模型列表响应
 */
public class ModelsResponse {
    /**
     * 对象类型，其值为list
     */
    @FieldStatus(required = true)
    private String object;
    /**
     * 模型对象列表
     */
    @FieldStatus(required = true)
    private List<Model> data;

    public String getObject() {
        return object;
    }
    public void setObject(String object) {
        this.object = object;
    }

    public List<Model> getData() {
        return data;
    }
    public void setData(List<Model> data) {
        this.data = data;
    }
}
