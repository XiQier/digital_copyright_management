package com.qukuailian.drp.modules.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qukuailian.drp.modules.trade.entity.CartItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * CartItemMapper 数据访问接口。
 * 继承 `BaseMapper<CartItem>`，负责 `CartItem` 相关数据的基础 CRUD 与条件查询。
 */
@Mapper
public interface CartItemMapper extends BaseMapper<CartItem> {
}
