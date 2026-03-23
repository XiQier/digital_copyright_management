package com.qukuailian.drp.modules.contract.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qukuailian.drp.modules.contract.entity.Contract;
import org.apache.ibatis.annotations.Mapper;

/**
 * ContractMapper 数据访问接口。
 * 继承 `BaseMapper<Contract>`，负责 `Contract` 相关数据的基础 CRUD 与条件查询。
 */
@Mapper
public interface ContractMapper extends BaseMapper<Contract> {
}
