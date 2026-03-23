package com.qukuailian.drp.modules.evidence.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

/**
 * EvidenceRecord 实体类。
 * 对应数据库表 `evidence_record`，用于承载持久化字段并配合 MyBatis-Plus 完成对象关系映射。
 */
@TableName("evidence_record")
public class EvidenceRecord {
    private Long id;
    private String bizType;
    private Long bizId;
    private String fileHashSha256;
    private String evidenceHashSha256;
    private Long signerUserId;
    private String signerCertFingerprint;
    private java.time.LocalDateTime ts;
    private String chainId;
    private String txHash;
    private Long blockNumber;
    private String explorerUrl;
    private String status;
    private String failReason;
    private java.time.LocalDateTime createdAt;
    private java.time.LocalDateTime updatedAt;

    public EvidenceRecord() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getBizType() { return bizType; }
    public void setBizType(String bizType) { this.bizType = bizType; }
    public Long getBizId() { return bizId; }
    public void setBizId(Long bizId) { this.bizId = bizId; }
    public String getFileHashSha256() { return fileHashSha256; }
    public void setFileHashSha256(String fileHashSha256) { this.fileHashSha256 = fileHashSha256; }
    public String getEvidenceHashSha256() { return evidenceHashSha256; }
    public void setEvidenceHashSha256(String evidenceHashSha256) { this.evidenceHashSha256 = evidenceHashSha256; }
    public Long getSignerUserId() { return signerUserId; }
    public void setSignerUserId(Long signerUserId) { this.signerUserId = signerUserId; }
    public String getSignerCertFingerprint() { return signerCertFingerprint; }
    public void setSignerCertFingerprint(String signerCertFingerprint) { this.signerCertFingerprint = signerCertFingerprint; }
    public java.time.LocalDateTime getTs() { return ts; }
    public void setTs(java.time.LocalDateTime ts) { this.ts = ts; }
    public String getChainId() { return chainId; }
    public void setChainId(String chainId) { this.chainId = chainId; }
    public String getTxHash() { return txHash; }
    public void setTxHash(String txHash) { this.txHash = txHash; }
    public Long getBlockNumber() { return blockNumber; }
    public void setBlockNumber(Long blockNumber) { this.blockNumber = blockNumber; }
    public String getExplorerUrl() { return explorerUrl; }
    public void setExplorerUrl(String explorerUrl) { this.explorerUrl = explorerUrl; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getFailReason() { return failReason; }
    public void setFailReason(String failReason) { this.failReason = failReason; }
    public java.time.LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.time.LocalDateTime createdAt) { this.createdAt = createdAt; }
    public java.time.LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(java.time.LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
