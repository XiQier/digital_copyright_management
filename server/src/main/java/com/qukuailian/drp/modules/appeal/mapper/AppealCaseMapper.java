package com.qukuailian.drp.modules.appeal.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qukuailian.drp.modules.appeal.entity.AppealCase;
import org.apache.ibatis.annotations.Mapper;

/**
 * AppealCaseMapper 数据访问接口。
 * 继承 `BaseMapper<AppealCase>`，负责 `AppealCase` 相关数据的基础 CRUD 与条件查询。
 */
@Mapper
public interface AppealCaseMapper extends BaseMapper<AppealCase> {
}
