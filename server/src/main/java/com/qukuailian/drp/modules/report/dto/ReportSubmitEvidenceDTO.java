package com.qukuailian.drp.modules.report.dto;

/**
 * 举报提交证据项 DTO
 */
/**
 * ReportSubmitEvidenceDTO 数据传输对象。
 * 用于在接口层和服务层之间传递结构化业务数据。
 */
public class ReportSubmitEvidenceDTO {
    private String type; // SCREENSHOT/FILE
    private String fileUrl;
    private String fileHash;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public String getFileHash() {
        return fileHash;
    }

    public void setFileHash(String fileHash) {
        this.fileHash = fileHash;
    }
}

