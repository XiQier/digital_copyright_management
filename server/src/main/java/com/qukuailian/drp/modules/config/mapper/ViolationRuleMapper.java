package com.qukuailian.drp.modules.config.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qukuailian.drp.modules.config.entity.ViolationRule;
import org.apache.ibatis.annotations.Mapper;

/**
 * ViolationRuleMapper 数据访问接口。
 * 继承 `BaseMapper<ViolationRule>`，负责 `ViolationRule` 相关数据的基础 CRUD 与条件查询。
 */
@Mapper
public interface ViolationRuleMapper extends BaseMapper<ViolationRule> {
}
