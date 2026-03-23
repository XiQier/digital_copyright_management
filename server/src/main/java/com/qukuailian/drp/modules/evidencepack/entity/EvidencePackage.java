package com.qukuailian.drp.modules.evidencepack.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

/**
 * EvidencePackage 实体类。
 * 对应数据库表 `evidence_package`，用于承载持久化字段并配合 MyBatis-Plus 完成对象关系映射。
 */
@TableName("evidence_package")
public class EvidencePackage {
    private Long id;
    private String packageNo;
    private Long requestUserId;
    private String relatedType;
    private Long relatedId;
    private String pdfUrl;
    private String pdfHashSha256;
    private String caSignStatus;
    private String tsaStatus;
    private String tsaTokenBase64;
    private LocalDateTime tsaTime;
    private String status;
    private String failReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 链上存证扩展字段（来自 evidence_record，不落库）
    @TableField(exist = false)
    private String evidenceTxHash;

    @TableField(exist = false)
    private String evidenceHashSha256;

    @TableField(exist = false)
    private String evidenceExplorerUrl;

    @TableField(exist = false)
    private Long evidenceBlockNumber;

    public EvidencePackage() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPackageNo() { return packageNo; }
    public void setPackageNo(String packageNo) { this.packageNo = packageNo; }
    public Long getRequestUserId() { return requestUserId; }
    public void setRequestUserId(Long requestUserId) { this.requestUserId = requestUserId; }
    public String getRelatedType() { return relatedType; }
    public void setRelatedType(String relatedType) { this.relatedType = relatedType; }
    public Long getRelatedId() { return relatedId; }
    public void setRelatedId(Long relatedId) { this.relatedId = relatedId; }
    public String getPdfUrl() { return pdfUrl; }
    public void setPdfUrl(String pdfUrl) { this.pdfUrl = pdfUrl; }
    public String getPdfHashSha256() { return pdfHashSha256; }
    public void setPdfHashSha256(String pdfHashSha256) { this.pdfHashSha256 = pdfHashSha256; }
    public String getCaSignStatus() { return caSignStatus; }
    public void setCaSignStatus(String caSignStatus) { this.caSignStatus = caSignStatus; }
    public String getTsaStatus() { return tsaStatus; }
    public void setTsaStatus(String tsaStatus) { this.tsaStatus = tsaStatus; }
    public String getTsaTokenBase64() { return tsaTokenBase64; }
    public void setTsaTokenBase64(String tsaTokenBase64) { this.tsaTokenBase64 = tsaTokenBase64; }
    public LocalDateTime getTsaTime() { return tsaTime; }
    public void setTsaTime(LocalDateTime tsaTime) { this.tsaTime = tsaTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getFailReason() { return failReason; }
    public void setFailReason(String failReason) { this.failReason = failReason; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getEvidenceTxHash() { return evidenceTxHash; }
    public void setEvidenceTxHash(String evidenceTxHash) { this.evidenceTxHash = evidenceTxHash; }
    public String getEvidenceHashSha256() { return evidenceHashSha256; }
    public void setEvidenceHashSha256(String evidenceHashSha256) { this.evidenceHashSha256 = evidenceHashSha256; }
    public String getEvidenceExplorerUrl() { return evidenceExplorerUrl; }
    public void setEvidenceExplorerUrl(String evidenceExplorerUrl) { this.evidenceExplorerUrl = evidenceExplorerUrl; }
    public Long getEvidenceBlockNumber() { return evidenceBlockNumber; }
    public void setEvidenceBlockNumber(Long evidenceBlockNumber) { this.evidenceBlockNumber = evidenceBlockNumber; }
}
