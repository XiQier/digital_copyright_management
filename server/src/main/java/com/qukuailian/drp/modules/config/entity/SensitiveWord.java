package com.qukuailian.drp.modules.config.entity;

import com.baomidou.mybatisplus.annotation.TableName;

/**
 * SensitiveWord 实体类。
 * 对应数据库表 `sensitive_word`，用于承载持久化字段并配合 MyBatis-Plus 完成对象关系映射。
 */
@TableName("sensitive_word")
public class SensitiveWord {
    private Long id;
    private String word;
    private String category;
    private String level;
    private Integer enabled;
    private java.time.LocalDateTime createdAt;
    private java.time.LocalDateTime updatedAt;

    public SensitiveWord() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getWord() { return word; }
    public void setWord(String word) { this.word = word; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }
    public Integer getEnabled() { return enabled; }
    public void setEnabled(Integer enabled) { this.enabled = enabled; }
    public java.time.LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.time.LocalDateTime createdAt) { this.createdAt = createdAt; }
    public java.time.LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(java.time.LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
