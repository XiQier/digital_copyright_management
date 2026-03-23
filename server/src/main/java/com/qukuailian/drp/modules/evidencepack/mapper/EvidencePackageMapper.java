package com.qukuailian.drp.modules.evidencepack.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qukuailian.drp.modules.evidencepack.entity.EvidencePackage;
import org.apache.ibatis.annotations.Mapper;

/**
 * EvidencePackageMapper 数据访问接口。
 * 继承 `BaseMapper<EvidencePackage>`，负责 `EvidencePackage` 相关数据的基础 CRUD 与条件查询。
 */
@Mapper
public interface EvidencePackageMapper extends BaseMapper<EvidencePackage> {
}
