package com.duskrainfall.deepseekadapter.chatcompletions.message.content;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;
import com.fasterxml.jackson.annotation.JsonValue;
import org.jetbrains.annotations.Nullable;

/**
 * 图片内容块
 */
public class ImageContentPart extends ContentPart {
    /**
     * 图片URL
     */
    @FieldStatus(required = true)
    private ImageUrl imageUrl;

    public ImageContentPart() {
        super(Type.IMAGE_URL);
    }

    public ImageUrl getImageUrl() {
        return imageUrl;
    }
    public void setImageUrl(ImageUrl imageUrl) {
        this.imageUrl = imageUrl;
    }

    /**
     * 包括网络链接和base64形式的图片URL
     */
    public static class ImageUrl {
        /**
         * low 将图片缩小到 512x512
         * high、original 与 auto 保留原图
         */
        public enum Detail {
            LOW("low"),
            HIGH("high"), ORIGINAL("original"), AUTO("auto");

            private final String value;

            Detail(String value) {
                this.value = value;
            }
            @JsonValue
            public String getValue() {
                return value;
            }
        }

        /**
         * 图片的 http(s) URL（最多 8192 个字符）（未校验）
         * 或 base64 编码的 data URL（data:image/jpeg;base64,...
         * 支持的格式：JPEG、PNG、GIF、WebP
         */
        @FieldStatus(required = true)
        private String url;
        /**
         * 控制图片的处理方式
         */
        @FieldStatus
        @Nullable
        private Detail detail;

        public String getUrl() {
            return url;
        }
        public void setUrl(String url) {
            this.url = url;
        }

        @Nullable
        public Detail getDetail() {
            return detail;
        }
        public void setDetail(@Nullable Detail detail) {
            this.detail = detail;
        }
    }
}
