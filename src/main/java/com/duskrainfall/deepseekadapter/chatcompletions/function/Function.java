package com.duskrainfall.deepseekadapter.chatcompletions.function;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;
import org.jetbrains.annotations.Nullable;

/**
 * function调用需求描述
 */
public class Function extends CalledFunction{
    /**
     * function 的功能描述，供模型理解何时以及如何调用该 function
     */
    @FieldStatus
    @Nullable
    private String description;
    /**
     * function 的输入参数，以 JSON Schema 对象描述
     */
    @FieldStatus
    @Nullable
    private JSONSchema parameters;

    @Nullable
    public String getDescription() {
        return description;
    }
    public void setDescription(@Nullable String description) {
        this.description = description;
    }

    @Nullable
    public JSONSchema getParameters() {
        return parameters;
    }
    public void setParameters(@Nullable JSONSchema parameters) {
        this.parameters = parameters;
    }
}
