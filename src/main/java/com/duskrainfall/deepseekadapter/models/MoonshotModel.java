package com.duskrainfall.deepseekadapter.models;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;

/**
 * Moonshot版本的模型元数据
 */
public class MoonshotModel extends Model {
    /**
     * 模型创建时的 Unix 时间戳
     */
    @FieldStatus
    private Long created;
    /**
     * 模型支持的最大上下文长度（tokens）
     */
    @FieldStatus
    private Integer contextLength;
    /**
     * 是否支持图片输入
     */
    @FieldStatus
    private Boolean supportsImageIn;
    /**
     * 是否支持视频输入
     */
    @FieldStatus
    private Boolean supportsVideoIn;
    /**
     * 是否支持深度思考
     */
    @FieldStatus
    private Boolean supportsReasoning;

    public Long getCreated() {
        return created;
    }
    public void setCreated(Long created) {
        this.created = created;
    }

    public Integer getContextLength() {
        return contextLength;
    }
    public void setContextLength(Integer contextLength) {
        this.contextLength = contextLength;
    }

    public Boolean getSupportsImageIn() {
        return supportsImageIn;
    }
    public void setSupportsImageIn(Boolean supportsImageIn) {
        this.supportsImageIn = supportsImageIn;
    }

    public Boolean getSupportsVideoIn() {
        return supportsVideoIn;
    }
    public void setSupportsVideoIn(Boolean supportsVideoIn) {
        this.supportsVideoIn = supportsVideoIn;
    }

    public Boolean getSupportsReasoning() {
        return supportsReasoning;
    }
    public void setSupportsReasoning(Boolean supportsReasoning) {
        this.supportsReasoning = supportsReasoning;
    }
}
