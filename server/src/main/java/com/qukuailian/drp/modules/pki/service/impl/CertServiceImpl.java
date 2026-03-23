package com.qukuailian.drp.modules.pki.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qukuailian.drp.common.exception.BusinessException;
import com.qukuailian.drp.common.exception.ErrorCode;
import com.qukuailian.drp.modules.auth.entity.SysUserCert;
import com.qukuailian.drp.modules.auth.mapper.SysUserCertMapper;
import com.qukuailian.drp.modules.contract.entity.ContractSignature;
import com.qukuailian.drp.modules.contract.mapper.ContractSignatureMapper;
import com.qukuailian.drp.modules.evidence.entity.EvidenceRecord;
import com.qukuailian.drp.modules.evidence.mapper.EvidenceRecordMapper;
import com.qukuailian.drp.modules.pki.service.CertService;
import com.qukuailian.drp.modules.pki.utils.CertUtil;
import com.qukuailian.drp.modules.trade.entity.LicenseTermSign;
import com.qukuailian.drp.modules.trade.mapper.LicenseTermSignMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.bouncycastle.util.io.pem.PemObject;
import org.bouncycastle.util.io.pem.PemWriter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.io.StringWriter;
import java.security.KeyPair;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.cert.X509Certificate;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * PKI 证书服务实现。
 * 负责签发用户证书、绑定公钥、吊销证书以及汇总签名历史。
 */
@Service
public class CertServiceImpl implements CertService {

    private static final Logger log = LoggerFactory.getLogger(CertServiceImpl.class);

    @Resource
    private SysUserCertMapper certMapper;

    @Resource
    private LicenseTermSignMapper licenseTermSignMapper;

    @Resource
    private ContractSignatureMapper contractSignatureMapper;

    @Resource
    private EvidenceRecordMapper evidenceRecordMapper;

    /**
     * 为指定用户签发证书。
     * 这是平台建立用户可信身份的关键步骤。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysUserCert issueCertificate(Long userId) {
        try {
            // 1. 生成密钥对
            KeyPair keyPair = CertUtil.generateKeyPair();
            
            // 2. 生成模拟证书 (演示版使用自签)
            X509Certificate certificate = CertUtil.generateCert("User_" + userId, keyPair.getPublic(), keyPair.getPrivate());
            
            // 3. 转换 PEM 格式
            StringWriter sw = new StringWriter();
            try (PemWriter pw = new PemWriter(sw)) {
                pw.writeObject(new PemObject("CERTIFICATE", certificate.getEncoded()));
            }
            String certPem = sw.toString();
            
            // 4. 计算指纹
            String fingerprint = CertUtil.getFingerprint(certificate.getEncoded());
            
            // 5. 吊销旧证书
            SysUserCert oldCert = new SysUserCert();
            oldCert.setStatus("REVOKED");
            oldCert.setRevokedAt(LocalDateTime.now());
            certMapper.update(oldCert, new LambdaQueryWrapper<SysUserCert>()
                    .eq(SysUserCert::getUserId, userId)
                    .eq(SysUserCert::getStatus, "ISSUED"));

            // 6. 保存新证书
            SysUserCert cert = new SysUserCert();
            cert.setUserId(userId);
            cert.setSerialNo(certificate.getSerialNumber().toString());
            cert.setCertPem(certPem);
            cert.setFingerprintSha256(fingerprint);
            cert.setStatus("ISSUED");
            cert.setIssuedAt(LocalDateTime.ofInstant(certificate.getNotBefore().toInstant(), ZoneId.systemDefault()));
            cert.setExpiresAt(LocalDateTime.ofInstant(certificate.getNotAfter().toInstant(), ZoneId.systemDefault()));
            cert.setCreatedAt(LocalDateTime.now());

            certMapper.insert(cert);
            
            log.info("Certificate issued for user: {}, fingerprint: {}", userId, fingerprint);
            return cert;
        } catch (Exception e) {
            log.error("Failed to issue certificate", e);
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "证书签发失败: " + e.getMessage());
        }
    }

    /**
     * 绑定浏览器公钥并签发/更新证书
     * 注意：这里不会保存私钥，后端只保存包含公钥的证书，用于后续验签。
     */
    /**
     * 绑定浏览器或客户端公钥并签发证书。
     * 前端完成本地密钥生成后，会通过这里把公钥纳入平台证书体系。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysUserCert bindPublicKey(Long userId, String publicKeyPem) {
        try {
            if (publicKeyPem == null || publicKeyPem.isEmpty()) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "publicKeyPem 不能为空");
            }

            // 1. 解析前端传来的 PEM 公钥（SPKI）
            PublicKey clientPublicKey = parsePublicKey(publicKeyPem);

            // 2. 平台生成一个用于签发证书的临时密钥对（充当简化的 CA 私钥）
            KeyPair issuerKeyPair = CertUtil.generateKeyPair();

            // 3. 使用「浏览器公钥」作为证书公钥，由平台私钥签发证书
            X509Certificate certificate = CertUtil.generateCert("User_" + userId, clientPublicKey, issuerKeyPair.getPrivate());

            // 4. 转换 PEM 格式
            StringWriter sw = new StringWriter();
            try (PemWriter pw = new PemWriter(sw)) {
                pw.writeObject(new PemObject("CERTIFICATE", certificate.getEncoded()));
            }
            String certPem = sw.toString();

            // 5. 计算指纹
            String fingerprint = CertUtil.getFingerprint(certificate.getEncoded());

            // 6. 吊销旧证书
            SysUserCert oldCert = new SysUserCert();
            oldCert.setStatus("REVOKED");
            oldCert.setRevokedAt(LocalDateTime.now());
            certMapper.update(oldCert, new LambdaQueryWrapper<SysUserCert>()
                    .eq(SysUserCert::getUserId, userId)
                    .eq(SysUserCert::getStatus, "ISSUED"));

            // 7. 保存新证书
            SysUserCert cert = new SysUserCert();
            cert.setUserId(userId);
            cert.setSerialNo(certificate.getSerialNumber().toString());
            cert.setCertPem(certPem);
            cert.setFingerprintSha256(fingerprint);
            cert.setStatus("ISSUED");
            cert.setIssuedAt(LocalDateTime.ofInstant(certificate.getNotBefore().toInstant(), ZoneId.systemDefault()));
            cert.setExpiresAt(LocalDateTime.ofInstant(certificate.getNotAfter().toInstant(), ZoneId.systemDefault()));
            cert.setCreatedAt(LocalDateTime.now());

            certMapper.insert(cert);

            log.info("Certificate (bind public key) issued for user: {}, fingerprint: {}", userId, fingerprint);
            return cert;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to bind public key & issue certificate", e);
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "绑定公钥/证书签发失败: " + e.getMessage());
        }
    }

    /**
     * 解析 PEM 格式的 RSA 公钥（BEGIN PUBLIC KEY）
     */
    private PublicKey parsePublicKey(String publicKeyPem) throws Exception {
        String normalized = publicKeyPem
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s+", "");
        byte[] keyBytes = Base64.getDecoder().decode(normalized);
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return keyFactory.generatePublic(keySpec);
    }

    /**
     * 吊销证书。
     * 当证书失效、泄露或用户身份状态变化时，需要通过这里停止其继续被信任。
     */
    @Override
    public void revokeCertificate(Long certId) {
        SysUserCert cert = certMapper.selectById(certId);
        if (cert == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);
        }
        cert.setStatus("REVOKED");
        cert.setRevokedAt(LocalDateTime.now());
        certMapper.updateById(cert);
    }

    /**
     * 查询用户当前有效证书。
     * 验签和签名展示通常都依赖这张活动证书。
     */
    @Override
    public SysUserCert getActiveCertByUserId(Long userId) {
        return certMapper.selectOne(new LambdaQueryWrapper<SysUserCert>()
                .eq(SysUserCert::getUserId, userId)
                .eq(SysUserCert::getStatus, "ISSUED")
                // 证书未过期
                .gt(SysUserCert::getExpiresAt, LocalDateTime.now())
                .last("LIMIT 1"));
    }

    /**
     * 按证书指纹查询证书。
     * 适合用摘要值快速定位唯一证书记录。
     */
    @Override
    public SysUserCert getCertByFingerprint(String fingerprint) {
        return certMapper.selectOne(new LambdaQueryWrapper<SysUserCert>()
                .eq(SysUserCert::getFingerprintSha256, fingerprint));
    }

    /**
     * 汇总用户的签名日志。
     * 这样前端可以展示用户在哪些关键业务节点完成过签名。
     */
    @Override
    public List<Map<String, Object>> getUserSignatureLogs(Long userId) {
        List<Map<String, Object>> logs = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        // 查询授权条款签署记录
        List<LicenseTermSign> licenseSigns = licenseTermSignMapper.selectList(
                new LambdaQueryWrapper<LicenseTermSign>()
                        .eq(LicenseTermSign::getUserId, userId)
                        .orderByDesc(LicenseTermSign::getSignedAt)
                        .last("LIMIT 50"));

        for (LicenseTermSign sign : licenseSigns) {
            Map<String, Object> log = new HashMap<>();
            log.put("action", "签署授权条款");
            log.put("target", "订单 ORD-" + sign.getOrderId());
            log.put("time", sign.getSignedAt().format(formatter));
            log.put("status", "SUCCESS");
            logs.add(log);
        }

        // 查询合同签署记录
        List<ContractSignature> contractSigns = contractSignatureMapper.selectList(
                new LambdaQueryWrapper<ContractSignature>()
                        .eq(ContractSignature::getUserId, userId)
                        .orderByDesc(ContractSignature::getSignedAt)
                        .last("LIMIT 50"));

        for (ContractSignature sign : contractSigns) {
            Map<String, Object> log = new HashMap<>();
            log.put("action", "签署合同");
            log.put("target", "合同 CON-" + sign.getContractId());
            log.put("time", sign.getSignedAt().format(formatter));
            log.put("status", "SUCCESS");
            logs.add(log);
        }

        // 查询存证记录（作品确权上链、合同上链等）
        List<EvidenceRecord> evidenceRecords = evidenceRecordMapper.selectList(
                new LambdaQueryWrapper<EvidenceRecord>()
                        .eq(EvidenceRecord::getSignerUserId, userId)
                        .orderByDesc(EvidenceRecord::getTs)
                        .last("LIMIT 50"));

        for (EvidenceRecord record : evidenceRecords) {
            Map<String, Object> log = new HashMap<>();
            String actionName = getEvidenceActionName(record.getBizType());
            log.put("action", actionName);
            log.put("target", getEvidenceTarget(record.getBizType(), record.getBizId()));
            log.put("time", record.getTs().format(formatter));
            log.put("status", "SUCCESS".equals(record.getStatus()) ? "SUCCESS" : "FAILED");
            logs.add(log);
        }

        // 按时间倒序排序
        logs.sort((a, b) -> {
            String timeA = (String) a.get("time");
            String timeB = (String) b.get("time");
            return timeB.compareTo(timeA);
        });

        // 只返回最近20条
        return logs.size() > 20 ? logs.subList(0, 20) : logs;
    }

    /**
     * 根据业务类型获取操作名称
     */
    /**
     * 根据业务类型生成签名动作名称。
     * 用于把底层存证类型转换成更友好的展示文本。
     */
    private String getEvidenceActionName(String bizType) {
        if (bizType == null) {
            return "存证上链";
        }
        switch (bizType) {
            case "WORK":
                return "作品确权上链";
            case "CONTRACT":
                return "合同上链存证";
            case "EVIDENCE_PACKAGE":
                return "证据包上链";
            case "REPORT":
                return "举报上链存证";
            case "APPEAL":
                return "申诉上链存证";
            default:
                return "存证上链";
        }
    }

    /**
     * 根据业务类型和ID生成目标描述
     */
    /**
     * 根据业务类型和主键生成签名目标描述。
     * 有助于在签名历史里直观说明这次签名对应的是哪份业务材料。
     */
    private String getEvidenceTarget(String bizType, Long bizId) {
        if (bizType == null || bizId == null) {
            return "未知";
        }
        switch (bizType) {
            case "WORK":
                return "作品 #" + bizId;
            case "CONTRACT":
                return "合同 CON-" + bizId;
            case "EVIDENCE_PACKAGE":
                return "证据包 PKG-" + bizId;
            case "REPORT":
                return "举报 RPT-" + bizId;
            case "APPEAL":
                return "申诉 APP-" + bizId;
            default:
                return bizType + " #" + bizId;
        }
    }
}
