package com.duskrainfall.deepseekadapter.chatcompletions.toolcall;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;
import com.duskrainfall.deepseekadapter.chatcompletions.function.ModelCalledFunction;
import com.duskrainfall.deepseekadapter.chatcompletions.tool.Tool;
import org.jetbrains.annotations.Nullable;

/**
 * 模型生成的tool调用（流式）
 */
public class StreamModelToolCall {
    /**
     * 流式块顺序
     */
    @FieldStatus(required = true)
    private Integer index;
    /**
     * tool 调用的 ID
     */
    @FieldStatus
    @Nullable
    private String id;

    @FieldStatus
    @Nullable
    private Tool.Type type;
    /**
     * 模型调用的 function
     */
    @FieldStatus
    @Nullable
    private ModelCalledFunction function;

    public Integer getIndex() {
        return index;
    }
    public void setIndex(Integer index) {
        this.index = index;
    }

    @Nullable
    public String getId() {
        return id;
    }
    public void setId(@Nullable String id) {
        this.id = id;
    }

    @Nullable
    public Tool.Type getType() {
        return type;
    }
    public void setType(@Nullable Tool.Type type) {
        this.type = type;
    }

    @Nullable
    public ModelCalledFunction getFunction() {
        return function;
    }
    public void setFunction(@Nullable ModelCalledFunction function) {
        this.function = function;
    }
}
