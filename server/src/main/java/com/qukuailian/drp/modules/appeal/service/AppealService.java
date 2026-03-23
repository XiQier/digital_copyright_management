package com.qukuailian.drp.modules.appeal.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qukuailian.drp.modules.appeal.entity.AppealCase;

import java.util.List;

/**
 * AppealService 服务接口。
 * 定义该模块对外暴露的核心业务能力，便于控制器依赖抽象、实现类专注具体逻辑。
 */
public interface AppealService extends IService<AppealCase> {

    /**
     * 提交申诉（关键操作验签）
     */
    AppealCase submitAppeal(Long reportId, Long punishmentId, String reason);

    /**
     * 查询我的申诉列表
     */
    List<AppealCase> listMyAppeals();

    /**
     * 管理员获取所有申诉列表
     */
    List<AppealCase> listAllAppeals();

    /**
     * 管理员申诉裁决
     */
    void decide(Long appealId, String decision, String decisionReason);
}
