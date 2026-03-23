package com.qukuailian.drp.modules.report.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qukuailian.drp.modules.report.entity.ReportEvidence;
import org.apache.ibatis.annotations.Mapper;

/**
 * ReportEvidenceMapper 数据访问接口。
 * 继承 `BaseMapper<ReportEvidence>`，负责 `ReportEvidence` 相关数据的基础 CRUD 与条件查询。
 */
@Mapper
public interface ReportEvidenceMapper extends BaseMapper<ReportEvidence> {
}

