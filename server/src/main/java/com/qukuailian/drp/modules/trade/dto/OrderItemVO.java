package com.qukuailian.drp.modules.trade.dto;

import java.math.BigDecimal;

/**
 * 订单项视图对象（包含作品关键信息）
 */
/**
 * OrderItemVO 视图对象。
 * 用于承载后端聚合后的展示字段，方便前端页面直接渲染。
 */
public class OrderItemVO {
    private Long id;
    private Long orderId;
    private Long workId;
    private String workTitle;
    private String workType;
    private BigDecimal price;
    // 前端展示缩略图/大图所需的文件地址
    private String fileUrl;
    private String thumbnail;

    public OrderItemVO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public Long getWorkId() { return workId; }
    public void setWorkId(Long workId) { this.workId = workId; }

    public String getWorkTitle() { return workTitle; }
    public void setWorkTitle(String workTitle) { this.workTitle = workTitle; }

    public String getWorkType() { return workType; }
    public void setWorkType(String workType) { this.workType = workType; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }

    public String getThumbnail() { return thumbnail; }
    public void setThumbnail(String thumbnail) { this.thumbnail = thumbnail; }
}

