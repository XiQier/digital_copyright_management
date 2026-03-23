package com.qukuailian.drp.modules.trade.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

/**
 * LicenseToken 实体类。
 * 对应数据库表 `license_token`，用于承载持久化字段并配合 MyBatis-Plus 完成对象关系映射。
 */
@TableName("license_token")
public class LicenseToken {
    private Long id;
    private Long orderId;
    private String tokenJwt;
    private String tokenHashSha256;
    private LocalDateTime issuedAt;
    private LocalDateTime expiresAt;
    private String status;

    /**
     * 对应的合同ID（非数据库字段，通过订单ID在合同表中查询）
     */
    @TableField(exist = false)
    private Long contractId;

    public LicenseToken() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public String getTokenJwt() { return tokenJwt; }
    public void setTokenJwt(String tokenJwt) { this.tokenJwt = tokenJwt; }
    public String getTokenHashSha256() { return tokenHashSha256; }
    public void setTokenHashSha256(String tokenHashSha256) { this.tokenHashSha256 = tokenHashSha256; }
    public LocalDateTime getIssuedAt() { return issuedAt; }
    public void setIssuedAt(LocalDateTime issuedAt) { this.issuedAt = issuedAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Long getContractId() { return contractId; }
    public void setContractId(Long contractId) { this.contractId = contractId; }
}
