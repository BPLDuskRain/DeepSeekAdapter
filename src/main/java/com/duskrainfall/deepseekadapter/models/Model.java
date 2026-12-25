package com.duskrainfall.deepseekadapter.models;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * 描述一个可通过 API 使用的模型
 */
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "owned_by",
        visible = true,
        defaultImpl = Model.class
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = DeepseekModel.class, name = Model.OWNED_BY_DEEPSEEK),
        @JsonSubTypes.Type(value = MoonshotModel.class, name = Model.OWNED_BY_MOONSHOT)
})
public class Model {
    public static final String OWNED_BY_DEEPSEEK = "deepseek";
    public static final String OWNED_BY_MOONSHOT = "moonshot";
    /**
     * 模型的标识符，用于在 API 接口中引用该模型
     */
    @FieldStatus(required = true)
    private String id;
    /**
     * 对象的类型，其值为 model
     */
    @FieldStatus(required = true)
    private String object;
    /**
     * 拥有该模型的组织
     */
    @FieldStatus(required = true)
    private String ownedBy;

    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }

    public String getObject() {
        return object;
    }
    public void setObject(String object) {
        this.object = object;
    }

    public String getOwnedBy() {
        return ownedBy;
    }
    public void setOwnedBy(String ownedBy) {
        this.ownedBy = ownedBy;
    }
}
