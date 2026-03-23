package com.qukuailian.drp.modules.evidencepack.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

/**
 * EvidencePackageItem 实体类。
 * 对应数据库表 `evidence_package_item`，用于承载持久化字段并配合 MyBatis-Plus 完成对象关系映射。
 */
@TableName("evidence_package_item")
public class EvidencePackageItem {
    private Long id;
    private Long packageId;
    private String itemType;
    private Long refId;
    private String fileHashSha256;
    private String txHash;
    private LocalDateTime createdAt;

    public EvidencePackageItem() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPackageId() { return packageId; }
    public void setPackageId(Long packageId) { this.packageId = packageId; }
    public String getItemType() { return itemType; }
    public void setItemType(String itemType) { this.itemType = itemType; }
    public Long getRefId() { return refId; }
    public void setRefId(Long refId) { this.refId = refId; }
    public String getFileHashSha256() { return fileHashSha256; }
    public void setFileHashSha256(String fileHashSha256) { this.fileHashSha256 = fileHashSha256; }
    public String getTxHash() { return txHash; }
    public void setTxHash(String txHash) { this.txHash = txHash; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
