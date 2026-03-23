package com.qukuailian.drp.modules.config.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qukuailian.drp.modules.config.entity.SensitiveWord;

import java.util.List;

/**
 * SensitiveWordService 服务接口。
 * 定义该模块对外暴露的核心业务能力，便于控制器依赖抽象、实现类专注具体逻辑。
 */
public interface SensitiveWordService extends IService<SensitiveWord> {
    /**
     * 校验文本是否包含敏感词
     */
    boolean containsSensitiveWord(String text);

    /**
     * 过滤文本中的敏感词（替换为*）
     */
    String filterSensitiveWord(String text);

    /**
     * 获取所有启用的敏感词列表
     */
    List<String> getEnabledWords();

    /**
     * 获取文本中命中的敏感词（去重）。
     */
    List<String> getMatchedSensitiveWords(String text);
}
