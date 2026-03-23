package com.qukuailian.drp.modules.contract.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qukuailian.drp.modules.contract.entity.ContractSignature;
import org.apache.ibatis.annotations.Mapper;

/**
 * ContractSignatureMapper 数据访问接口。
 * 继承 `BaseMapper<ContractSignature>`，负责 `ContractSignature` 相关数据的基础 CRUD 与条件查询。
 */
@Mapper
public interface ContractSignatureMapper extends BaseMapper<ContractSignature> {
}
