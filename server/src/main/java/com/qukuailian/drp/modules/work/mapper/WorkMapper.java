package com.qukuailian.drp.modules.work.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qukuailian.drp.modules.work.entity.Work;
import org.apache.ibatis.annotations.Mapper;

/**
 * WorkMapper 数据访问接口。
 * 继承 `BaseMapper<Work>`，负责 `Work` 相关数据的基础 CRUD 与条件查询。
 */
@Mapper
public interface WorkMapper extends BaseMapper<Work> {
}
