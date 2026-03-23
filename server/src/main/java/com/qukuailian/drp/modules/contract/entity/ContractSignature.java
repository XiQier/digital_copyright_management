package com.qukuailian.drp.modules.contract.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

/**
 * ContractSignature 实体类。
 * 对应数据库表 `contract_signature`，用于承载持久化字段并配合 MyBatis-Plus 完成对象关系映射。
 */
@TableName("contract_signature")
public class ContractSignature {
    private Long id;
    private Long contractId;
    private Long userId;
    private String certFingerprint;
    private String signPayloadHash;
    private String signatureBase64;
    private LocalDateTime signedAt;

    public ContractSignature() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getContractId() { return contractId; }
    public void setContractId(Long contractId) { this.contractId = contractId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getCertFingerprint() { return certFingerprint; }
    public void setCertFingerprint(String certFingerprint) { this.certFingerprint = certFingerprint; }
    public String getSignPayloadHash() { return signPayloadHash; }
    public void setSignPayloadHash(String signPayloadHash) { this.signPayloadHash = signPayloadHash; }
    public String getSignatureBase64() { return signatureBase64; }
    public void setSignatureBase64(String signatureBase64) { this.signatureBase64 = signatureBase64; }
    public LocalDateTime getSignedAt() { return signedAt; }
    public void setSignedAt(LocalDateTime signedAt) { this.signedAt = signedAt; }
}
