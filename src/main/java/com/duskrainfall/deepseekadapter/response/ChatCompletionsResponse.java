package com.duskrainfall.deepseekadapter.response;

import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 上下文补全API响应
 */
public class ChatCompletionsResponse {
    private static final String OBJECT_TYPE = "chat.completion";
    /**
     * 该对话的唯一标识符
     */
    private String id;
    /**
     * 模型生成的 completion 的选择列表
     */
    private List<Choice> choices;
    /**
     * 创建聊天完成时的 Unix 时间戳（以秒为单位）
     */
    private Long created;
    /**
     * 生成该 completion 的模型名
     */
    private String model;
    /**
     * 模型后端配置记录
     */
    private String systemFingerprint;
    /**
     * 对象的类型, 其值为 chat.completion
     */
    private String object;
    /**
     * 该对话补全请求的用量信息
     */
    @Nullable
    private Usage usage;


    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }

    public List<Choice> getChoices() {
        return choices;
    }
    public void setChoices(List<Choice> choices) {
        this.choices = choices;
    }

    public Long getCreated() {
        return created;
    }
    public void setCreated(Long created) {
        this.created = created;
    }

    public String getModel() {
        return model;
    }
    public void setModel(String model) {
        this.model = model;
    }

    public String getSystemFingerprint() {
        return systemFingerprint;
    }
    public void setSystemFingerprint(String systemFingerprint) {
        this.systemFingerprint = systemFingerprint;
    }

    public String getObject() {
        return object;
    }
    public void setObject(String object) {
        this.object = object;
    }

    @Nullable
    public Usage getUsage() {
        return usage;
    }
    public void setUsage(@Nullable Usage usage) {
        this.usage = usage;
    }
}
