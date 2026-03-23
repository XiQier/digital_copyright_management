package com.qukuailian.drp.modules.config.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qukuailian.drp.modules.config.entity.ViolationRule;

/**
 * ViolationRuleService 服务接口。
 * 定义该模块对外暴露的核心业务能力，便于控制器依赖抽象、实现类专注具体逻辑。
 */
public interface ViolationRuleService extends IService<ViolationRule> {
    /**
     * 执行处罚逻辑
     */
    void applyPunishment(Long userId, String ruleCode, String sourceBizType, Long sourceBizId, Long targetWorkId);
}
