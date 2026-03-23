package com.qukuailian.drp.modules.trade.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

/**
 * CartItem 实体类。
 * 对应数据库表 `cart_item`，用于承载持久化字段并配合 MyBatis-Plus 完成对象关系映射。
 */
@TableName("cart_item")
public class CartItem {
    private Long id;
    private Long userId;
    private Long workId;
    private Integer quantity;
    private LocalDateTime createdAt;

    public CartItem() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getWorkId() { return workId; }
    public void setWorkId(Long workId) { this.workId = workId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
