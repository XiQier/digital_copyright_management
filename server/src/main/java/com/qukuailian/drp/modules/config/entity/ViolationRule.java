package com.qukuailian.drp.modules.config.entity;

import com.baomidou.mybatisplus.annotation.TableName;

/**
 * ViolationRule 实体类。
 * 对应数据库表 `violation_rule`，用于承载持久化字段并配合 MyBatis-Plus 完成对象关系映射。
 */
@TableName("violation_rule")
public class ViolationRule {
    private Long id;
    private String ruleCode;
    private String name;
    private String description;
    private Integer enabled;
    private String punishmentJson;
    private java.time.LocalDateTime createdAt;
    private java.time.LocalDateTime updatedAt;

    public ViolationRule() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRuleCode() { return ruleCode; }
    public void setRuleCode(String ruleCode) { this.ruleCode = ruleCode; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getEnabled() { return enabled; }
    public void setEnabled(Integer enabled) { this.enabled = enabled; }
    public String getPunishmentJson() { return punishmentJson; }
    public void setPunishmentJson(String punishmentJson) { this.punishmentJson = punishmentJson; }
    public java.time.LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.time.LocalDateTime createdAt) { this.createdAt = createdAt; }
    public java.time.LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(java.time.LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
