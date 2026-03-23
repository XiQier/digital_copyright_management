package com.qukuailian.drp.modules.notification.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

/**
 * SiteMessage 实体类。
 * 对应数据库表 `site_message`，用于承载持久化字段并配合 MyBatis-Plus 完成对象关系映射。
 */
@TableName("site_message")
public class SiteMessage {
    private Long id;
    private Long userId;
    private String title;
    private String content;
    private Boolean readFlag;
    private LocalDateTime createdAt;

    public SiteMessage() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Boolean getReadFlag() { return readFlag; }
    public void setReadFlag(Boolean readFlag) { this.readFlag = readFlag; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
