package com.qukuailian.drp.modules.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qukuailian.drp.modules.auth.entity.SysUserCert;
import org.apache.ibatis.annotations.Mapper;

/**
 * SysUserCertMapper 数据访问接口。
 * 继承 `BaseMapper<SysUserCert>`，负责 `SysUserCert` 相关数据的基础 CRUD 与条件查询。
 */
@Mapper
public interface SysUserCertMapper extends BaseMapper<SysUserCert> {
}
