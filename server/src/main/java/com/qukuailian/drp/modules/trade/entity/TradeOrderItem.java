package com.qukuailian.drp.modules.trade.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * TradeOrderItem 实体类。
 * 对应数据库表 `trade_order_item`，用于承载持久化字段并配合 MyBatis-Plus 完成对象关系映射。
 */
@TableName("trade_order_item")
public class TradeOrderItem {
    private Long id;
    private Long orderId;
    private Long workId;
    private BigDecimal price;
    private String licenseScope;
    private LocalDateTime licenseExpireAt;
    private LocalDateTime createdAt;

    public TradeOrderItem() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getWorkId() { return workId; }
    public void setWorkId(Long workId) { this.workId = workId; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getLicenseScope() { return licenseScope; }
    public void setLicenseScope(String licenseScope) { this.licenseScope = licenseScope; }
    public LocalDateTime getLicenseExpireAt() { return licenseExpireAt; }
    public void setLicenseExpireAt(LocalDateTime licenseExpireAt) { this.licenseExpireAt = licenseExpireAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
