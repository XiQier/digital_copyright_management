package com.qukuailian.drp.modules.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qukuailian.drp.modules.trade.entity.TradeOrder;
import org.apache.ibatis.annotations.Mapper;

/**
 * TradeOrderMapper 数据访问接口。
 * 继承 `BaseMapper<TradeOrder>`，负责 `TradeOrder` 相关数据的基础 CRUD 与条件查询。
 */
@Mapper
public interface TradeOrderMapper extends BaseMapper<TradeOrder> {
}
