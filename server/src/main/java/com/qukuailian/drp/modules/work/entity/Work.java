package com.qukuailian.drp.modules.work.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Work 实体类。
 * 对应数据库表 `work`，用于承载持久化字段并配合 MyBatis-Plus 完成对象关系映射。
 */
@TableName("work")
public class Work {
    private Long id;
    private Long creatorId;
    private String title;
    private String workType;
    private String description;
    private String fileUrl;
    private String fileHashSha256;
    private java.math.BigDecimal priceAmount;
    private String currency;
    private String status;
    private String auditReason;
    
    @com.baomidou.mybatisplus.annotation.TableLogic
    private Integer deleted;
    
    private java.time.LocalDateTime createdAt;
    private java.time.LocalDateTime updatedAt;

    /** 存证记录ID（非数据库字段，查询时填充） */
    @TableField(exist = false)
    private Long evidenceId;
    /** 存证哈希（非数据库字段，已上链时填充） */
    @TableField(exist = false)
    private String evidenceHashSha256;
    /** 交易哈希（非数据库字段，已上链时填充） */
    @TableField(exist = false)
    private String txHash;
    /** 区块高度（非数据库字段，已上链时填充） */
    @TableField(exist = false)
    private Long blockNumber;
    /** 区块链浏览器链接（非数据库字段，已上链时填充） */
    @TableField(exist = false)
    private String explorerUrl;

    /** 销售量（非数据库字段，根据订单表统计） */
    @TableField(exist = false)
    private Integer sales;

    /** 收入金额（非数据库字段，根据订单表统计） */
    @TableField(exist = false)
    private BigDecimal income;

    public Work() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCreatorId() { return creatorId; }
    public void setCreatorId(Long creatorId) { this.creatorId = creatorId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getWorkType() { return workType; }
    public void setWorkType(String workType) { this.workType = workType; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }
    public String getFileHashSha256() { return fileHashSha256; }
    public void setFileHashSha256(String fileHashSha256) { this.fileHashSha256 = fileHashSha256; }
    public java.math.BigDecimal getPriceAmount() { return priceAmount; }
    public void setPriceAmount(java.math.BigDecimal priceAmount) { this.priceAmount = priceAmount; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getAuditReason() { return auditReason; }
    public void setAuditReason(String auditReason) { this.auditReason = auditReason; }
    public Integer getDeleted() { return deleted; }
    public void setDeleted(Integer deleted) { this.deleted = deleted; }
    public java.time.LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.time.LocalDateTime createdAt) { this.createdAt = createdAt; }
    public java.time.LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(java.time.LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public Long getEvidenceId() { return evidenceId; }
    public void setEvidenceId(Long evidenceId) { this.evidenceId = evidenceId; }
    public String getEvidenceHashSha256() { return evidenceHashSha256; }
    public void setEvidenceHashSha256(String evidenceHashSha256) { this.evidenceHashSha256 = evidenceHashSha256; }
    public String getTxHash() { return txHash; }
    public void setTxHash(String txHash) { this.txHash = txHash; }
    public Long getBlockNumber() { return blockNumber; }
    public void setBlockNumber(Long blockNumber) { this.blockNumber = blockNumber; }
    public String getExplorerUrl() { return explorerUrl; }
    public void setExplorerUrl(String explorerUrl) { this.explorerUrl = explorerUrl; }
    public Integer getSales() { return sales; }
    public void setSales(Integer sales) { this.sales = sales; }
    public BigDecimal getIncome() { return income; }
    public void setIncome(BigDecimal income) { this.income = income; }
}
