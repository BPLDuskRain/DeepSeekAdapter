package com.duskrainfall.deepseekadapter.chatcompletions.toolcall;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;
import com.duskrainfall.deepseekadapter.chatcompletions.toolcall.action.Action;
import com.fasterxml.jackson.annotation.JsonValue;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 一次系统工具调用的结果
 */
public class SingleServerToolCall {
    /**
     * 可能的工具枚举
     */
    public enum Type {
        DEEPSEEK_WEB_SEARCH("deepseek_web_search"),
        DEEPSEEK_READ_URL("deepseek_read_url");

        private final String value;
        Type(String value) {
            this.value = value;
        }
        @JsonValue
        public String getValue() {
            return value;
        }
    }
    /**
     * 详细工具调用类型
     */
    public enum Kind {
        SEARCH("search"),
        DEEP_SEARCH("deep_search"),
        READ_LINK("read_link"),
        IMAGE_SEARCH("image_search"),
        DEEP_IMAGE_SEARCH("deep_image_search");

        private final String value;
        Kind(String value) {
            this.value = value;
        }
        @JsonValue
        public String getValue() {
            return value;
        }
    }
    /**
     * 调用完成/无结果（失败）
     */
    public enum Status {
        COMPLETED("completed"),
        FAILED("failed");

        private final String value;
        Status(String value) {
            this.value = value;
        }
        @JsonValue
        public String getValue() {
            return value;
        }
    }
    /**
     * 搜索结果
     */
    public static class Source {
        /**
         * 搜索结果类型
         */
        @FieldStatus(required = true)
        private String type;
        /**
         * 搜索结果URL
         */
        @FieldStatus(required = true)
        private String url;
        /**
         * 搜索结果标题
         */
        @FieldStatus(required = true)
        private String title;
        /**
         * 搜索结果摘要
         */
        @FieldStatus(required = true)
        private String snippet;
        /**
         * 搜索结果站点名称
         */
        @FieldStatus(required = true, nullable = true)
        @Nullable
        private String siteName;
        /**
         * 搜索结果站点图标
         */
        @FieldStatus(required = true, nullable = true)
        @Nullable
        private String siteIcon;
        /**
         * 搜索结果发布时间
         */
        @FieldStatus(required = true, nullable = true)
        @Nullable
        private String publishedAt;

        public String getType() {
            return type;
        }
        public void setType(String type) {
            this.type = type;
        }

        public String getUrl() {
            return url;
        }
        public void setUrl(String url) {
            this.url = url;
        }

        public String getTitle() {
            return title;
        }
        public void setTitle(String title) {
            this.title = title;
        }

        public String getSnippet() {
            return snippet;
        }
        public void setSnippet(String snippet) {
            this.snippet = snippet;
        }

        @Nullable
        public String getSiteName() {
            return siteName;
        }
        public void setSiteName(@Nullable String siteName) {
            this.siteName = siteName;
        }

        @Nullable
        public String getSiteIcon() {
            return siteIcon;
        }
        public void setSiteIcon(@Nullable String siteIcon) {
            this.siteIcon = siteIcon;
        }

        @Nullable
        public String getPublishedAt() {
            return publishedAt;
        }
        public void setPublishedAt(@Nullable String publishedAt) {
            this.publishedAt = publishedAt;
        }
    }

    /**
     * 阅读的页面
     */
    public static class Page {
        /**
         * 页面的URL
         */
        @FieldStatus(required = true)
        private String url;
        /**
         * 页面的标题
         */
        @FieldStatus(required = true, nullable = true)
        @Nullable
        private String title;
        /**
         * 页面的发布时间
         */
        @FieldStatus(required = true, nullable = true)
        @Nullable
        private String publishedAt;

        public String getUrl() {
            return url;
        }
        public void setUrl(String url) {
            this.url = url;
        }

        @Nullable
        public String getTitle() {
            return title;
        }
        public void setTitle(@Nullable String title) {
            this.title = title;
        }

        @Nullable
        public String getPublishedAt() {
            return publishedAt;
        }
        public void setPublishedAt(@Nullable String publishedAt) {
            this.publishedAt = publishedAt;
        }
    }
    /**
     * 调用失败
     */
    public static class Error {
        /**
         * 调用失败时的code
         */
        public enum Code {
            URL_NOT_ACCESSIBLE("url_not_accessible"),
            URL_NOT_ALLOWED("url_not_allowed"),
            UNAVAILABLE("unavailable");

            private final String value;
            Code(String value) {
                this.value = value;
            }
            @JsonValue
            public String getValue() {
                return value;
            }
        }

        @FieldStatus(required = true)
        private Code code;

        public Code getCode() {
            return code;
        }
        public void setCode(Code code) {
            this.code = code;
        }
    }

    /**
     * 调用序号
     */
    @FieldStatus(required = true)
    private Integer index;
    /**
     * 调用ID
     */
    @FieldStatus(required = true)
    private String id;
    /**
     * 调用的工具
     */
    @FieldStatus(required = true)
    private Type type;
    /**
     * 详细工具类型
     */
    @FieldStatus(required = true)
    private Kind kind;
    /**
     * 行动参数
     */
    @FieldStatus(required = true)
    private Action action;
    /**
     * 调用状态
     */
    @FieldStatus(required = true)
    private Status status;
    /**
     * 搜索结果 仅search存在
     */
    @FieldStatus
    @Nullable
    private List<Source> sources;
    /**
     * 阅读页面，仅非search存在
     */
    @FieldStatus
    @Nullable
    private Page page;
    /**
     * 页面签名，仅read_link存在
     */
    @FieldStatus
    @Nullable
    private String signature;
    /**
     * 调用失败时的code 仅failed存在
     */
    @FieldStatus
    @Nullable
    private Error error;

    public Integer getIndex() {
        return index;
    }
    public void setIndex(Integer index) {
        this.index = index;
    }

    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }

    public Type getType() {
        return type;
    }
    public void setType(Type type) {
        this.type = type;
    }

    public Kind getKind() {
        return kind;
    }
    public void setKind(Kind kind) {
        this.kind = kind;
    }

    public Action getAction() {
        return action;
    }
    public void setAction(Action action) {
        this.action = action;
    }

    public Status getStatus() {
        return status;
    }
    public void setStatus(Status status) {
        this.status = status;
    }

    @Nullable
    public List<Source> getSources() {
        return sources;
    }
    public void setSources(@Nullable List<Source> sources) {
        this.sources = sources;
    }

    @Nullable
    public Page getPage() {
        return page;
    }
    public void setPage(@Nullable Page page) {
        this.page = page;
    }

    @Nullable
    public String getSignature() {
        return signature;
    }
    public void setSignature(@Nullable String signature) {
        this.signature = signature;
    }

    @Nullable
    public Error getError() {
        return error;
    }
    public void setError(@Nullable Error error) {
        this.error = error;
    }
}
