package com.qukuailian.drp.modules.evidence.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qukuailian.drp.common.auth.UserContext;
import com.qukuailian.drp.common.exception.BusinessException;
import com.qukuailian.drp.common.exception.ErrorCode;
import com.qukuailian.drp.modules.auth.entity.SysUserCert;
import com.qukuailian.drp.modules.pki.service.CertService;
import com.qukuailian.drp.modules.evidence.entity.EvidenceRecord;
import com.qukuailian.drp.modules.evidence.mapper.EvidenceRecordMapper;
import com.qukuailian.drp.modules.evidence.service.EvidenceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 统一存证服务实现。
 * 负责为作品、合同、举报、申诉等不同业务对象生成链上存证记录。
 */
@Service
public class EvidenceServiceImpl extends ServiceImpl<EvidenceRecordMapper, EvidenceRecord> implements EvidenceService {

    private static final Logger log = LoggerFactory.getLogger(EvidenceServiceImpl.class);

    @Resource
    private CertService certService;

    @Value("${blockchain.explorer-base-url:http://localhost:5173}")
    private String explorerBaseUrl;

    /**
     * 为业务对象创建链上存证。
     * 虽然示例项目可能使用模拟链数据，但这里抽象的是统一的可信留痕入口。
     */
    @Override
    public EvidenceRecord onChain(String bizType, Long bizId, String fileHash) {
        // 幂等检查
        EvidenceRecord existing = getOne(new LambdaQueryWrapper<EvidenceRecord>()
                .eq(EvidenceRecord::getBizType, bizType)
                .eq(EvidenceRecord::getBizId, bizId));
        if (existing != null) {
            return existing;
        }

        Long userId = UserContext.getUserId();
        SysUserCert cert = certService.getActiveCertByUserId(userId);
        if (cert == null) {
            throw new BusinessException(ErrorCode.CERT_INVALID, "用户未持有有效证书，请先联系管理员签发");
        }

        // 构造 EvidenceHash (SHA-256): bizType + bizId + fileHash + certFp
        String raw = bizType + bizId + fileHash + cert.getFingerprintSha256();
        String evidenceHash = calculateSHA256(raw);

        EvidenceRecord record = new EvidenceRecord();
        record.setBizType(bizType);
        record.setBizId(bizId);
        record.setFileHashSha256(fileHash);
        record.setEvidenceHashSha256(evidenceHash);
        record.setSignerUserId(userId);
        record.setSignerCertFingerprint(cert.getFingerprintSha256());
        record.setTs(LocalDateTime.now());
        record.setChainId("mock-chain-01");
        record.setCreatedAt(LocalDateTime.now());
        record.setUpdatedAt(LocalDateTime.now());

        // Mock 上链逻辑
        log.info("Mocking blockchain on-chain for biz: {}-{}", bizType, bizId);
        record.setTxHash("0x" + UUID.randomUUID().toString().replace("-", ""));
        record.setBlockNumber(System.currentTimeMillis() / 1000);
        record.setExplorerUrl(explorerBaseUrl.replaceAll("/$", "") + "/explorer/tx/" + record.getTxHash());
        record.setStatus("SUCCESS");

        save(record);
        return record;
    }

    /**
     * 按交易哈希查询存证记录。
     * 适合从区块浏览器地址反查到平台内对应业务数据。
     */
    @Override
    public EvidenceRecord getByTxHash(String txHash) {
        return getOne(new LambdaQueryWrapper<EvidenceRecord>()
                .eq(EvidenceRecord::getTxHash, txHash));
    }

    /**
     * 按业务类型和业务 ID 查询存证记录。
     * 业务详情页通常会用它来回填存证信息。
     */
    @Override
    public EvidenceRecord getByBiz(String bizType, Long bizId) {
        return getOne(new LambdaQueryWrapper<EvidenceRecord>()
                .eq(EvidenceRecord::getBizType, bizType)
                .eq(EvidenceRecord::getBizId, bizId));
    }

    /**
     * 查询最近的存证记录。
     * 便于后台或首页展示近期链上留痕动态。
     */
    @Override
    public java.util.List<EvidenceRecord> listRecent(int limit) {
        return list(new LambdaQueryWrapper<EvidenceRecord>()
                .eq(EvidenceRecord::getStatus, "SUCCESS")
                .orderByDesc(EvidenceRecord::getTs)
                .last("LIMIT " + limit));
    }

    /**
     * 计算文本摘要。
     * 当业务对象没有现成文件哈希时，可用该方法生成稳定的内容指纹。
     */
    private String calculateSHA256(String data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "SHA-256算法初始化失败");
        }
    }
}
