package com.qukuailian.drp.modules.work.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qukuailian.drp.modules.work.entity.WorkAuditLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * WorkAuditLogMapper 数据访问接口。
 * 继承 `BaseMapper<WorkAuditLog>`，负责 `WorkAuditLog` 相关数据的基础 CRUD 与条件查询。
 */
@Mapper
public interface WorkAuditLogMapper extends BaseMapper<WorkAuditLog> {
}
