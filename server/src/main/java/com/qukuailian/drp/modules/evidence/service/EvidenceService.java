package com.qukuailian.drp.modules.evidence.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qukuailian.drp.modules.evidence.entity.EvidenceRecord;

/**
 * EvidenceService 服务接口。
 * 定义该模块对外暴露的核心业务能力，便于控制器依赖抽象、实现类专注具体逻辑。
 */
public interface EvidenceService extends IService<EvidenceRecord> {
    EvidenceRecord onChain(String bizType, Long bizId, String fileHash);

    EvidenceRecord getByTxHash(String txHash);

    java.util.List<EvidenceRecord> listRecent(int limit);

    /**
     * 根据业务类型和业务ID查询存证记录（用于在业务详情页恢复链上状态）
     */
    EvidenceRecord getByBiz(String bizType, Long bizId);
}
