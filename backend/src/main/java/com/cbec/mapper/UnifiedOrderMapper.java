package com.cbec.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cbec.entity.UnifiedOrder;
import org.apache.ibatis.annotations.Mapper;

/**
 * 统一订单 · 数据访问
 */
@Mapper
public interface UnifiedOrderMapper extends BaseMapper<UnifiedOrder> {
}
