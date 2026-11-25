package com.cbec.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cbec.entity.Settlement;
import org.apache.ibatis.annotations.Mapper;

/**
 * 结算对账 · 数据访问
 */
@Mapper
public interface SettlementMapper extends BaseMapper<Settlement> {
}
