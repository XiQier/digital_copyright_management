package com.qukuailian.drp.modules.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qukuailian.drp.modules.trade.entity.TradeOrderItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * TradeOrderItemMapper 数据访问接口。
 * 继承 `BaseMapper<TradeOrderItem>`，负责 `TradeOrderItem` 相关数据的基础 CRUD 与条件查询。
 */
@Mapper
public interface TradeOrderItemMapper extends BaseMapper<TradeOrderItem> {
}
