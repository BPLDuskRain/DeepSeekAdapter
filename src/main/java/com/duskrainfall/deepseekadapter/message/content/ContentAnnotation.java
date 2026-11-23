package com.duskrainfall.deepseekadapter.message.content;

/**
 * 内容的引用
 */
public class ContentAnnotation {
    /**
     * 类型恒为url_citation
     */
    private String type;
    /**
     * 引用的url信息
     */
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
        private String url;
        /**
         * 标题，未知时为url
         */
        private String title;
        /**
         * 开始索引
         */
        private int startIndex;
        /**
         * 结束索引
         */
        private int endIndex;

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

        public int getStartIndex() {
            return startIndex;
        }
        public void setStartIndex(int startIndex) {
            this.startIndex = startIndex;
        }

        public int getEndIndex() {
            return endIndex;
        }
        public void setEndIndex(int endIndex) {
            this.endIndex = endIndex;
        }
    }
}