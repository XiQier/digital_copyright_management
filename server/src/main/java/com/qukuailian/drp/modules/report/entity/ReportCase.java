package com.qukuailian.drp.modules.report.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.qukuailian.drp.modules.report.dto.ReportSubmitEvidenceDTO;
import java.time.LocalDateTime;
import java.util.List;

/**
 * ReportCase 实体类。
 * 对应数据库表 `report_case`，用于承载持久化字段并配合 MyBatis-Plus 完成对象关系映射。
 */
@TableName("report_case")
public class ReportCase {
    private Long id;
    private String reportNo;
    private Long reporterId;
    private Long targetWorkId;
    private String infringingUrl;
    private String description;
    private String status;
    private String decision;
    private String decisionReason;
    private Long adminId;
    private LocalDateTime decidedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /** 举报材料（非数据库字段，详情接口填充） */
    @TableField(exist = false)
    private List<ReportSubmitEvidenceDTO> evidenceFiles;

    /** 举报人显示名（非数据库字段，详情接口填充） */
    @TableField(exist = false)
    private String reporterName;

    /** 关联作品标题（非数据库字段，详情接口填充） */
    @TableField(exist = false)
    private String workTitle;

    public ReportCase() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getReportNo() { return reportNo; }
    public void setReportNo(String reportNo) { this.reportNo = reportNo; }
    public Long getReporterId() { return reporterId; }
    public void setReporterId(Long reporterId) { this.reporterId = reporterId; }
    public Long getTargetWorkId() { return targetWorkId; }
    public void setTargetWorkId(Long targetWorkId) { this.targetWorkId = targetWorkId; }
    public String getInfringingUrl() { return infringingUrl; }
    public void setInfringingUrl(String infringingUrl) { this.infringingUrl = infringingUrl; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }
    public String getDecisionReason() { return decisionReason; }
    public void setDecisionReason(String decisionReason) { this.decisionReason = decisionReason; }
    public Long getAdminId() { return adminId; }
    public void setAdminId(Long adminId) { this.adminId = adminId; }
    public LocalDateTime getDecidedAt() { return decidedAt; }
    public void setDecidedAt(LocalDateTime decidedAt) { this.decidedAt = decidedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public List<ReportSubmitEvidenceDTO> getEvidenceFiles() { return evidenceFiles; }
    public void setEvidenceFiles(List<ReportSubmitEvidenceDTO> evidenceFiles) { this.evidenceFiles = evidenceFiles; }

    public String getReporterName() { return reporterName; }
    public void setReporterName(String reporterName) { this.reporterName = reporterName; }

    public String getWorkTitle() { return workTitle; }
    public void setWorkTitle(String workTitle) { this.workTitle = workTitle; }
}
