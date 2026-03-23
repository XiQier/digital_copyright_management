package com.qukuailian.drp.modules.evidencepack.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qukuailian.drp.modules.evidencepack.entity.EvidencePackage;

import java.util.List;

/**
 * EvidencePackService 服务接口。
 * 定义该模块对外暴露的核心业务能力，便于控制器依赖抽象、实现类专注具体逻辑。
 */
public interface EvidencePackService extends IService<EvidencePackage> {

    /**
     * 一键生成证据包
     *
     * @param relatedType 业务类型: WORK/ORDER/REPORT
     * @param relatedId   业务ID
     */
    EvidencePackage createPackage(String relatedType, Long relatedId);

    /**
     * 获取我的证据包列表
     */
    List<EvidencePackage> listMyPackages();
}
