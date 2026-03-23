package com.qukuailian.drp.modules.appeal.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

/**
 * AppealCase 实体类。
 * 对应数据库表 `appeal_case`，用于承载持久化字段并配合 MyBatis-Plus 完成对象关系映射。
 */
@TableName("appeal_case")
public class AppealCase {
    private Long id;
    private String appealNo;
    private Long reportId;
    private Long punishmentId;
    private Long appellantId;
    private String reason;
    private String status;
    private Long adminId;
    private String decisionReason;
    private LocalDateTime decidedAt;
    private LocalDateTime createdAt;

    public AppealCase() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getAppealNo() { return appealNo; }
    public void setAppealNo(String appealNo) { this.appealNo = appealNo; }
    public Long getReportId() { return reportId; }
    public void setReportId(Long reportId) { this.reportId = reportId; }
    public Long getPunishmentId() { return punishmentId; }
    public void setPunishmentId(Long punishmentId) { this.punishmentId = punishmentId; }
    public Long getAppellantId() { return appellantId; }
    public void setAppellantId(Long appellantId) { this.appellantId = appellantId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Long getAdminId() { return adminId; }
    public void setAdminId(Long adminId) { this.adminId = adminId; }
    public String getDecisionReason() { return decisionReason; }
    public void setDecisionReason(String decisionReason) { this.decisionReason = decisionReason; }
    public LocalDateTime getDecidedAt() { return decidedAt; }
    public void setDecidedAt(LocalDateTime decidedAt) { this.decidedAt = decidedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
