package com.qukuailian.drp.modules.punishment.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qukuailian.drp.modules.punishment.entity.PunishmentAction;

/**
 * PunishmentService 服务接口。
 * 定义该模块对外暴露的核心业务能力，便于控制器依赖抽象、实现类专注具体逻辑。
 */
public interface PunishmentService {

    /**
     * 分页查询处罚记录
     */
    Page<PunishmentAction> page(String status, Long page, Long pageSize);

    /**
     * 撤销处罚记录
     */
    void revoke(Long id);

    /**
     * 获取当前用户的处罚列表
     */
    java.util.List<PunishmentAction> getMyPunishments();
}

