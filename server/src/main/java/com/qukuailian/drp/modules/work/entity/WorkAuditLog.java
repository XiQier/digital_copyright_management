package com.qukuailian.drp.modules.work.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * WorkAuditLog 实体类。
 * 对应数据库表 `work_audit_log`，用于承载持久化字段并配合 MyBatis-Plus 完成对象关系映射。
 */
@TableName("work_audit_log")
public class WorkAuditLog {
    private Long id;
    private Long workId;
    private Long auditorId;
    private String action;
    private String reason;
    private java.time.LocalDateTime createdAt;

    public WorkAuditLog() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getWorkId() { return workId; }
    public void setWorkId(Long workId) { this.workId = workId; }
    public Long getAuditorId() { return auditorId; }
    public void setAuditorId(Long auditorId) { this.auditorId = auditorId; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public java.time.LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.time.LocalDateTime createdAt) { this.createdAt = createdAt; }
}
