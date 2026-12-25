package com.duskrainfall.deepseekadapter.chatcompletions.message.content;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;

/**
 * 内容的引用
 */
public class ContentAnnotation {
    /**
     * 类型恒为url_citation
     */
    @FieldStatus(required = true)
    private String type;
    /**
     * 引用的url信息
     */
    @FieldStatus(required = true)
    private UrlCitation urlCitation;

    public String getType() {
        return type;
    }
    public void setType(String type) {
        this.type = type;
    }

    public UrlCitation getUrlCitation() {
        return urlCitation;
    }
    public void setUrlCitation(UrlCitation urlCitation) {
        this.urlCitation = urlCitation;
    }

    /**
     * url信息
     */
    public static class UrlCitation {
        /**
         * url
         */
        @FieldStatus(required = true)
        private String url;
        /**
         * 标题，未知时为url
         */
        @FieldStatus(required = true)
        private String title;
        /**
         * 开始索引
         */
        @FieldStatus(required = true)
        private Integer startIndex;
        /**
         * 结束索引
         */
        @FieldStatus(required = true)
        private Integer endIndex;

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

        public Integer getStartIndex() {
            return startIndex;
        }
        public void setStartIndex(Integer startIndex) {
            this.startIndex = startIndex;
        }

        public Integer getEndIndex() {
            return endIndex;
        }
        public void setEndIndex(Integer endIndex) {
            this.endIndex = endIndex;
        }
    }
}