package com.qukuailian.drp.modules.report.entity;

import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/**
 * ReportEvidence 实体类。
 * 对应数据库表 `report_evidence`，用于承载持久化字段并配合 MyBatis-Plus 完成对象关系映射。
 */
@TableName("report_evidence")
public class ReportEvidence {
    private Long id;
    private Long reportId;
    private String evidenceType;
    private String fileUrl;
    private String fileHashSha256;
    private LocalDateTime createdAt;

    public ReportEvidence() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getReportId() { return reportId; }
    public void setReportId(Long reportId) { this.reportId = reportId; }

    public String getEvidenceType() { return evidenceType; }
    public void setEvidenceType(String evidenceType) { this.evidenceType = evidenceType; }

    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }

    public String getFileHashSha256() { return fileHashSha256; }
    public void setFileHashSha256(String fileHashSha256) { this.fileHashSha256 = fileHashSha256; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

