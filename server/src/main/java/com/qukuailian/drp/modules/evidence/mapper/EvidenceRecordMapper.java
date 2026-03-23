package com.qukuailian.drp.modules.evidence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qukuailian.drp.modules.evidence.entity.EvidenceRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * EvidenceRecordMapper 数据访问接口。
 * 继承 `BaseMapper<EvidenceRecord>`，负责 `EvidenceRecord` 相关数据的基础 CRUD 与条件查询。
 */
@Mapper
public interface EvidenceRecordMapper extends BaseMapper<EvidenceRecord> {
}
