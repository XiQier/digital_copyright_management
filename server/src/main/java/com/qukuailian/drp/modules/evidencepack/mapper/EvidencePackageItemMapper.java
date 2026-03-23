package com.qukuailian.drp.modules.evidencepack.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qukuailian.drp.modules.evidencepack.entity.EvidencePackageItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * EvidencePackageItemMapper 数据访问接口。
 * 继承 `BaseMapper<EvidencePackageItem>`，负责 `EvidencePackageItem` 相关数据的基础 CRUD 与条件查询。
 */
@Mapper
public interface EvidencePackageItemMapper extends BaseMapper<EvidencePackageItem> {
}
