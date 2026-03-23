package com.qukuailian.drp.modules.notification.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qukuailian.drp.modules.notification.entity.SiteMessage;
import org.apache.ibatis.annotations.Mapper;

/**
 * SiteMessageMapper 数据访问接口。
 * 继承 `BaseMapper<SiteMessage>`，负责 `SiteMessage` 相关数据的基础 CRUD 与条件查询。
 */
@Mapper
public interface SiteMessageMapper extends BaseMapper<SiteMessage> {
}
