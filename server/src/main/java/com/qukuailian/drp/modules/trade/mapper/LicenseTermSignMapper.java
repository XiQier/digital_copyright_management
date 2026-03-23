package com.qukuailian.drp.modules.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qukuailian.drp.modules.trade.entity.LicenseTermSign;
import org.apache.ibatis.annotations.Mapper;

/**
 * LicenseTermSignMapper 数据访问接口。
 * 继承 `BaseMapper<LicenseTermSign>`，负责 `LicenseTermSign` 相关数据的基础 CRUD 与条件查询。
 */
@Mapper
public interface LicenseTermSignMapper extends BaseMapper<LicenseTermSign> {
}
