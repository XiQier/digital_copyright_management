package com.qukuailian.drp.modules.report.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qukuailian.drp.modules.report.entity.ReportCase;
import org.apache.ibatis.annotations.Mapper;

/**
 * ReportCaseMapper 数据访问接口。
 * 继承 `BaseMapper<ReportCase>`，负责 `ReportCase` 相关数据的基础 CRUD 与条件查询。
 */
@Mapper
public interface ReportCaseMapper extends BaseMapper<ReportCase> {
}
