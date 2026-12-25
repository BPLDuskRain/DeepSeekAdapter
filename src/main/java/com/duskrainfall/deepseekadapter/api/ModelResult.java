package com.duskrainfall.deepseekadapter.api;

import com.duskrainfall.deepseekadapter.response.ModelsResponse;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 模型元信息
 */
public class ModelResult {

    private String id;

    private String object;

    private String ownedBy;

    private String name;

    private Integer contextWindow;

    private Integer maxOutputTokens;

    private String[] inputModalities;

    private String[] outputModalities;

    private String[] supportLevels;

    private String defaultLevel;

    public static List<ModelResult> of(ModelsResponse response) {
        if (response == null) throw new IllegalArgumentException("Response is null.");

        List<ModelsResponse.Model> data = response.getData();
        if (data == null || data.isEmpty()) throw new IllegalArgumentException("Models is null.");

        List<ModelResult> modelResults = new ArrayList<>();
        for (ModelsResponse.Model model : data) {
            if (model == null) continue;

            ModelResult modelResult = new ModelResult();
            modelResult.setId(model.getId());
            modelResult.setObject(model.getObject());
            modelResult.setOwnedBy(model.getOwnedBy());
            modelResult.setName(model.getName());
            modelResult.setContextWindow(model.getContextWindow());
            modelResult.setMaxOutputTokens(model.getMaxOutputTokens());
            modelResult.setInputModalities(model.getInputModalities());
            modelResult.setOutputModalities(model.getOutputModalities());

            ModelsResponse.Model.Effort effort = model.getEffort();
            modelResult.setSupportLevels(effort == null ? null : effort.getSupportLevels());
            modelResult.setDefaultLevel(effort == null ? null : effort.getDefaultLevel());

            modelResults.add(modelResult);
        }
        return modelResults;
    }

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

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public Integer getContextWindow() {
        return contextWindow;
    }
    public void setContextWindow(Integer contextWindow) {
        this.contextWindow = contextWindow;
    }

    public Integer getMaxOutputTokens() {
        return maxOutputTokens;
    }
    public void setMaxOutputTokens(Integer maxOutputTokens) {
        this.maxOutputTokens = maxOutputTokens;
    }

    public String[] getInputModalities() {
        return inputModalities;
    }
    public void setInputModalities(String[] inputModalities) {
        this.inputModalities = inputModalities;
    }

    public String[] getOutputModalities() {
        return outputModalities;
    }
    public void setOutputModalities(String[] outputModalities) {
        this.outputModalities = outputModalities;
    }

    public String[] getSupportLevels() {
        return supportLevels;
    }
    public void setSupportLevels(String[] supportLevels) {
        this.supportLevels = supportLevels;
    }

    public String getDefaultLevel() {
        return defaultLevel;
    }
    public void setDefaultLevel(String defaultLevel) {
        this.defaultLevel = defaultLevel;
    }

    @Override
    public String toString() {
        return "ModelMeta{" +
                "id='" + id + '\'' +
                ", object='" + object + '\'' +
                ", ownedBy='" + ownedBy + '\'' +
                ", name='" + name + '\'' +
                ", contextWindow=" + contextWindow +
                ", maxOutputTokens=" + maxOutputTokens +
                ", inputModalities=" + Arrays.toString(inputModalities) +
                ", outputModalities=" + Arrays.toString(outputModalities) +
                ", supportLevels=" + Arrays.toString(supportLevels) +
                ", defaultLevel='" + defaultLevel + '\'' +
                '}';
    }
}
