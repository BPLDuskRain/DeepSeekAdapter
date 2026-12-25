package com.duskrainfall.deepseekadapter.api;

import com.duskrainfall.deepseekadapter.models.DeepseekModel;
import com.duskrainfall.deepseekadapter.models.Model;
import com.duskrainfall.deepseekadapter.models.MoonshotModel;
import com.duskrainfall.deepseekadapter.response.ModelsResponse;

import java.util.ArrayList;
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

    private String[] supportedLevels;

    private String defaultLevel;

    public static List<ModelResult> of(ModelsResponse response) {
        if (response == null) throw new IllegalArgumentException("Response is null.");

        List<Model> data = response.getData();
        if (data == null) throw new IllegalArgumentException("Models is null.");

        List<ModelResult> modelResults = new ArrayList<>();
        for (Model model : data) {
            if (model == null) continue;

            ModelResult modelResult = new ModelResult();
            modelResult.setId(model.getId());
            modelResult.setObject(model.getObject());

            String ownedBy = model.getOwnedBy();
            if (ownedBy == null || ownedBy.isBlank()) throw new IllegalArgumentException("OwnedBy is null or blank.");
            modelResult.setOwnedBy(ownedBy);
            switch (ownedBy) {
                case Model.OWNED_BY_DEEPSEEK -> {
                    if (!(model instanceof DeepseekModel deepseekModel)) throw new IllegalArgumentException("Not deepseek model.");
                    modelResult.setName(deepseekModel.getName());
                    modelResult.setContextWindow(deepseekModel.getContextWindow());
                    modelResult.setMaxOutputTokens(deepseekModel.getMaxOutputTokens());
                    modelResult.setInputModalities(deepseekModel.getInputModalities());
                    modelResult.setOutputModalities(deepseekModel.getOutputModalities());

                    DeepseekModel.Effort effort = deepseekModel.getEffort();
                    modelResult.setSupportedLevels(effort == null ? null : effort.getSupportedLevels());
                    modelResult.setDefaultLevel(effort == null ? null : effort.getDefaultLevel());
                }
                case Model.OWNED_BY_MOONSHOT -> {
                    if (!(model instanceof MoonshotModel moonshotModel)) throw new IllegalArgumentException("Not moonshot model.");
                    modelResult.setContextWindow(moonshotModel.getContextLength());

                    List<String> inputModalities = new ArrayList<>(3);
                    inputModalities.add("text");
                    if (Boolean.TRUE.equals(moonshotModel.getSupportsImageIn())) inputModalities.add("image");
                    if (Boolean.TRUE.equals(moonshotModel.getSupportsVideoIn())) inputModalities.add("video");
                    modelResult.setInputModalities(inputModalities.toArray(new String[0]));
                    modelResult.setOutputModalities(new String[]{"text"});
                }
                default -> {}
            }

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

    public String[] getSupportedLevels() {
        return supportedLevels;
    }
    public void setSupportedLevels(String[] supportedLevels) {
        this.supportedLevels = supportedLevels;
    }

    public String getDefaultLevel() {
        return defaultLevel;
    }
    public void setDefaultLevel(String defaultLevel) {
        this.defaultLevel = defaultLevel;
    }

}
