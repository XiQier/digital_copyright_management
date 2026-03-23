package com.qukuailian.drp.modules.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qukuailian.drp.modules.trade.entity.LicenseToken;
import org.apache.ibatis.annotations.Mapper;

/**
 * LicenseTokenMapper 数据访问接口。
 * 继承 `BaseMapper<LicenseToken>`，负责 `LicenseToken` 相关数据的基础 CRUD 与条件查询。
 */
@Mapper
public interface LicenseTokenMapper extends BaseMapper<LicenseToken> {
}
