package com.duskrainfall.deepseekadapter.utils;

public enum ModelProvider {
    DEEPSEEK, MOONSHOT;

    private static final String DEEPSEEK_CHAT_COMPLETIONS = "https://api.deepseek.com/chat/completions";
    private static final String DEEPSEEK_MODELS = "https://api.deepseek.com/models";

    private static final String MOONSHOT_CHAT_COMPLETIONS = "https://api.moonshot.cn/v1/chat/completions";
    private static final String MOONSHOT_MODELS = "https://api.moonshot.cn/v1/models";

    public String getChatCompletionsUrl() {
        return getChatCompletionsUrl(this);
    }
    public static String getChatCompletionsUrl(ModelProvider modelProvider) {
        if (modelProvider == null) throw new IllegalArgumentException("ModelProvider must be notnull.");
        return switch (modelProvider) {
            case DEEPSEEK -> DEEPSEEK_CHAT_COMPLETIONS;
            case MOONSHOT -> MOONSHOT_CHAT_COMPLETIONS;
            default -> throw new IllegalArgumentException("Unknown model provider: " + modelProvider);
        };
    }

    public String getModelsUrl() {
        return getModelsUrl(this);
    }
    public static String getModelsUrl(ModelProvider modelProvider) {
        if (modelProvider == null) throw new IllegalArgumentException("ModelProvider must be notnull.");
        return switch (modelProvider) {
            case DEEPSEEK -> DEEPSEEK_MODELS;
            case MOONSHOT -> MOONSHOT_MODELS;
            default -> throw new IllegalArgumentException("Unknown model provider: " + modelProvider);
        };
    }
}
