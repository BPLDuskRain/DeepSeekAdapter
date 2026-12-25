package com.duskrainfall.deepseekadapter.chatcompletions.message.content;

import com.duskrainfall.deepseekadapter.annotation.FieldStatus;
import org.jetbrains.annotations.Nullable;

/**
 * 文件内容块
 */
public class FileContentPart extends ContentPart {
    /**
     * 通过 Files API 上传的文件 ID，形如 file-api-...
     * 与 file_data 互斥
     */
    @FieldStatus
    @Nullable
    private String fileId;
    /**
     * 图片的 base64 编码 data URL（data:image/jpeg;base64,...）
     * 与 file_id 互斥
     */
    @FieldStatus
    @Nullable
    private String fileData;
    /**
     * 可选的文件名，仅在配合 file_data 时有效
     */
    @FieldStatus
    @Nullable
    private String filename;

    public FileContentPart() {
        super(Type.FILE);
    }

    @Nullable
    public String getFileId() {
        return fileId;
    }
    public void setFileId(@Nullable String fileId) {
        this.fileId = fileId;
    }

    @Nullable
    public String getFileData() {
        return fileData;
    }
    public void setFileData(@Nullable String fileData) {
        this.fileData = fileData;
    }

    @Nullable
    public String getFilename() {
        return filename;
    }
    public void setFilename(@Nullable String filename) {
        this.filename = filename;
    }
}
