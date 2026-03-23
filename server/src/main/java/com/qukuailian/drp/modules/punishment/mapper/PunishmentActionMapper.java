package com.qukuailian.drp.modules.punishment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qukuailian.drp.modules.punishment.entity.PunishmentAction;
import org.apache.ibatis.annotations.Mapper;

/**
 * PunishmentActionMapper 数据访问接口。
 * 继承 `BaseMapper<PunishmentAction>`，负责 `PunishmentAction` 相关数据的基础 CRUD 与条件查询。
 */
@Mapper
public interface PunishmentActionMapper extends BaseMapper<PunishmentAction> {
}

