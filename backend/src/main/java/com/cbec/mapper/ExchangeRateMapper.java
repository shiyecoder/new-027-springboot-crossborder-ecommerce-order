package com.cbec.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cbec.entity.ExchangeRate;
import org.apache.ibatis.annotations.Mapper;

/**
 * 汇率 · 数据访问
 */
@Mapper
public interface ExchangeRateMapper extends BaseMapper<ExchangeRate> {
}
