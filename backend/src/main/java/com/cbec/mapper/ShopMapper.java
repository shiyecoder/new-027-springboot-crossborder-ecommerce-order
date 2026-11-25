package com.cbec.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cbec.entity.Shop;
import org.apache.ibatis.annotations.Mapper;

/**
 * 平台店铺 · 数据访问
 */
@Mapper
public interface ShopMapper extends BaseMapper<Shop> {
}
