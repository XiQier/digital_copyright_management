package com.qukuailian.drp.modules.contract.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

/**
 * Contract 实体类。
 * 对应数据库表 `contract`，用于承载持久化字段并配合 MyBatis-Plus 完成对象关系映射。
 */
@TableName("contract")
public class Contract {
    private Long id;
    private Long orderId;
    private String contractNo;
    private String pdfUrl;
    private String fileHashSha256;
    private String status;
    private Boolean buyerSigned;
    private Boolean creatorSigned;
    private java.time.LocalDateTime buyerSignedAt;
    private java.time.LocalDateTime creatorSignedAt;
    private java.time.LocalDateTime createdAt;
    private java.time.LocalDateTime updatedAt;

    // 以下字段为扩展字段，不对应数据库列
    @TableField(exist = false)
    private String evidenceTxHash;

    @TableField(exist = false)
    private String evidenceHashSha256;

    @TableField(exist = false)
    private String evidenceExplorerUrl;

    // 展示用扩展字段：甲乙方姓名、合同正文
    @TableField(exist = false)
    private String buyerName;

    @TableField(exist = false)
    private String creatorName;

    /**
     * 合同正文内容（多行文本）。前端渲染和 PDF 生成都以此为准，确保内容一致。
     */
    @TableField(exist = false)
    private String content;

    public Contract() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public String getContractNo() { return contractNo; }
    public void setContractNo(String contractNo) { this.contractNo = contractNo; }
    public String getPdfUrl() { return pdfUrl; }
    public void setPdfUrl(String pdfUrl) { this.pdfUrl = pdfUrl; }
    public String getFileHashSha256() { return fileHashSha256; }
    public void setFileHashSha256(String fileHashSha256) { this.fileHashSha256 = fileHashSha256; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Boolean getBuyerSigned() { return buyerSigned; }
    public void setBuyerSigned(Boolean buyerSigned) { this.buyerSigned = buyerSigned; }
    public Boolean getCreatorSigned() { return creatorSigned; }
    public void setCreatorSigned(Boolean creatorSigned) { this.creatorSigned = creatorSigned; }
    public java.time.LocalDateTime getBuyerSignedAt() { return buyerSignedAt; }
    public void setBuyerSignedAt(java.time.LocalDateTime buyerSignedAt) { this.buyerSignedAt = buyerSignedAt; }
    public java.time.LocalDateTime getCreatorSignedAt() { return creatorSignedAt; }
    public void setCreatorSignedAt(java.time.LocalDateTime creatorSignedAt) { this.creatorSignedAt = creatorSignedAt; }
    public java.time.LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.time.LocalDateTime createdAt) { this.createdAt = createdAt; }
    public java.time.LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(java.time.LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getEvidenceTxHash() { return evidenceTxHash; }
    public void setEvidenceTxHash(String evidenceTxHash) { this.evidenceTxHash = evidenceTxHash; }
    public String getEvidenceHashSha256() { return evidenceHashSha256; }
    public void setEvidenceHashSha256(String evidenceHashSha256) { this.evidenceHashSha256 = evidenceHashSha256; }
    public String getEvidenceExplorerUrl() { return evidenceExplorerUrl; }
    public void setEvidenceExplorerUrl(String evidenceExplorerUrl) { this.evidenceExplorerUrl = evidenceExplorerUrl; }

    public String getBuyerName() { return buyerName; }
    public void setBuyerName(String buyerName) { this.buyerName = buyerName; }

    public String getCreatorName() { return creatorName; }
    public void setCreatorName(String creatorName) { this.creatorName = creatorName; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
