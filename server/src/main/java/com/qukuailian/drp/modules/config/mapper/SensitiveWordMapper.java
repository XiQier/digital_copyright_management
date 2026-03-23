package com.qukuailian.drp.modules.config.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qukuailian.drp.modules.config.entity.SensitiveWord;
import org.apache.ibatis.annotations.Mapper;

/**
 * SensitiveWordMapper 数据访问接口。
 * 继承 `BaseMapper<SensitiveWord>`，负责 `SensitiveWord` 相关数据的基础 CRUD 与条件查询。
 */
@Mapper
public interface SensitiveWordMapper extends BaseMapper<SensitiveWord> {
}
