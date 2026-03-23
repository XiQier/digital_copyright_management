package com.qukuailian.drp.modules.trade.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 购物车项视图对象（包含作品信息）
 */
/**
 * CartItemVO 视图对象。
 * 用于承载后端聚合后的展示字段，方便前端页面直接渲染。
 */
public class CartItemVO {
    private Long id;
    private Long userId;
    private Long workId;
    private Integer quantity;
    private LocalDateTime createdAt;
    
    // 作品信息
    private String title;
    private String description;
    private String workType;
    private BigDecimal priceAmount;
    private String fileUrl;
    private String thumbnail;
    private String creatorName;
    
    public CartItemVO() {}
    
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
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getWorkType() { return workType; }
    public void setWorkType(String workType) { this.workType = workType; }
    public BigDecimal getPriceAmount() { return priceAmount; }
    public void setPriceAmount(BigDecimal priceAmount) { this.priceAmount = priceAmount; }
    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }
    public String getThumbnail() { return thumbnail; }
    public void setThumbnail(String thumbnail) { this.thumbnail = thumbnail; }
    public String getCreatorName() { return creatorName; }
    public void setCreatorName(String creatorName) { this.creatorName = creatorName; }
}
