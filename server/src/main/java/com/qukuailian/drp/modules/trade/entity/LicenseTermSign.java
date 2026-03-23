package com.qukuailian.drp.modules.trade.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

/**
 * LicenseTermSign 实体类。
 * 对应数据库表 `license_term_sign`，用于承载持久化字段并配合 MyBatis-Plus 完成对象关系映射。
 */
@TableName("license_term_sign")
public class LicenseTermSign {
    private Long id;
    private Long orderId;
    private Long userId;
    private String termsVersion;
    private String licenseScope;
    private String certFingerprint;
    private String signPayloadHash;
    private String signatureBase64;
    private LocalDateTime signedAt;
    private LocalDateTime createdAt;

    public LicenseTermSign() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getTermsVersion() { return termsVersion; }
    public void setTermsVersion(String termsVersion) { this.termsVersion = termsVersion; }
    public String getLicenseScope() { return licenseScope; }
    public void setLicenseScope(String licenseScope) { this.licenseScope = licenseScope; }
    public String getCertFingerprint() { return certFingerprint; }
    public void setCertFingerprint(String certFingerprint) { this.certFingerprint = certFingerprint; }
    public String getSignPayloadHash() { return signPayloadHash; }
    public void setSignPayloadHash(String signPayloadHash) { this.signPayloadHash = signPayloadHash; }
    public String getSignatureBase64() { return signatureBase64; }
    public void setSignatureBase64(String signatureBase64) { this.signatureBase64 = signatureBase64; }
    public LocalDateTime getSignedAt() { return signedAt; }
    public void setSignedAt(LocalDateTime signedAt) { this.signedAt = signedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
