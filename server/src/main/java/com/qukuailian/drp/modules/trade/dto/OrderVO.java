package com.qukuailian.drp.modules.trade.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单视图对象（包含订单项和作品信息）
 */
/**
 * OrderVO 视图对象。
 * 用于承载后端聚合后的展示字段，方便前端页面直接渲染。
 */
public class OrderVO {
    private Long id;
    private String orderNo;
    private Long buyerId;
    private BigDecimal totalAmount;
    private String status;
    private String paymentProvider;
    private String paymentNo;
    private LocalDateTime paidAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // 扩展字段（用于前端显示）
    private String workTitle; // 作品名称（从订单项获取）
    private Integer itemCount; // 订单项数量
    private Boolean termsSigned; // 是否已签署授权条款
    // 订单项明细（前端需要展示每个作品的名称、类型和金额）
    private List<OrderItemVO> items;
    
    public OrderVO() {}
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
    public Long getBuyerId() { return buyerId; }
    public void setBuyerId(Long buyerId) { this.buyerId = buyerId; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getPaymentProvider() { return paymentProvider; }
    public void setPaymentProvider(String paymentProvider) { this.paymentProvider = paymentProvider; }
    public String getPaymentNo() { return paymentNo; }
    public void setPaymentNo(String paymentNo) { this.paymentNo = paymentNo; }
    public LocalDateTime getPaidAt() { return paidAt; }
    public void setPaidAt(LocalDateTime paidAt) { this.paidAt = paidAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    public String getWorkTitle() { return workTitle; }
    public void setWorkTitle(String workTitle) { this.workTitle = workTitle; }
    public Integer getItemCount() { return itemCount; }
    public void setItemCount(Integer itemCount) { this.itemCount = itemCount; }
    public Boolean getTermsSigned() { return termsSigned; }
    public void setTermsSigned(Boolean termsSigned) { this.termsSigned = termsSigned; }
    public List<OrderItemVO> getItems() { return items; }
    public void setItems(List<OrderItemVO> items) { this.items = items; }
}
