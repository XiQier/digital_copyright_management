package com.qukuailian.drp.modules.work.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qukuailian.drp.modules.work.entity.Work;

/**
 * WorkService 服务接口。
 * 定义该模块对外暴露的核心业务能力，便于控制器依赖抽象、实现类专注具体逻辑。
 */
public interface WorkService extends IService<Work> {
    void submitAudit(Long workId);
    void audit(Long workId, String action, String reason);
}
