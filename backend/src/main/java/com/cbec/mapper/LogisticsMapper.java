package com.cbec.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cbec.entity.Logistics;
import org.apache.ibatis.annotations.Mapper;

/**
 * 物流单 · 数据访问
 */
@Mapper
public interface LogisticsMapper extends BaseMapper<Logistics> {
}
