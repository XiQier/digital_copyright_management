package com.qukuailian.drp.modules.contract.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qukuailian.drp.modules.contract.entity.Contract;
import com.qukuailian.drp.modules.evidence.entity.EvidenceRecord;

import java.util.List;

/**
 * ContractService 服务接口。
 * 定义该模块对外暴露的核心业务能力，便于控制器依赖抽象、实现类专注具体逻辑。
 */
public interface ContractService extends IService<Contract> {

    /**
     * 支付完成后生成合同（幂等：同一 orderId 只生成一份）
     */
    Contract generateByPaidOrder(Long orderId);

    /**
     * 获取我的合同列表（买家）
     */
    List<Contract> listMyContracts();

    /**
     * 获取合同详情（附带甲乙方姓名、合同正文等扩展信息）
     */
    Contract getContractDetail(Long contractId);

    /**
     * 获取合同 PDF 文件字节（校验当前用户为买方或卖方）
     */
    byte[] getContractPdfBytes(Long contractId);

    /**
     * 签署合同（关键操作验签）
     */
    Contract signContract(Long contractId, String signAs);

    /**
     * 合同 hash 上链存证
     */
    EvidenceRecord onChainContract(Long contractId);
}
