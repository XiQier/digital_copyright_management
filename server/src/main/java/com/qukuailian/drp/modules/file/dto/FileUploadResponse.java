package com.qukuailian.drp.modules.file.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * FileUploadResponse 响应对象。
 * 用于向前端返回结构化结果，避免直接暴露内部实体。
 */
public class FileUploadResponse {

    private String fileUrl;
    private String fileHash;
    private String fileName;
    private Long size;

    public FileUploadResponse() {}

    public FileUploadResponse(String fileUrl, String fileHash, String fileName, Long size) {
        this.fileUrl = fileUrl;
        this.fileHash = fileHash;
        this.fileName = fileName;
        this.size = size;
    }

    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }
    public String getFileHash() { return fileHash; }
    public void setFileHash(String fileHash) { this.fileHash = fileHash; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public Long getSize() { return size; }
    public void setSize(Long size) { this.size = size; }

    public static FileUploadResponseBuilder builder() {
        return new FileUploadResponseBuilder();
    }

    public static class FileUploadResponseBuilder {
        private String fileUrl;
        private String fileHash;
        private String fileName;
        private Long size;

        public FileUploadResponseBuilder fileUrl(String fileUrl) {
            this.fileUrl = fileUrl;
            return this;
        }

        public FileUploadResponseBuilder fileHash(String fileHash) {
            this.fileHash = fileHash;
            return this;
        }

        public FileUploadResponseBuilder fileName(String fileName) {
            this.fileName = fileName;
            return this;
        }

        public FileUploadResponseBuilder size(Long size) {
            this.size = size;
            return this;
        }

        public FileUploadResponse build() {
            return new FileUploadResponse(fileUrl, fileHash, fileName, size);
        }
    }
}
