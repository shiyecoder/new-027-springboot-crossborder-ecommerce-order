package com.cbec.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cbec.entity.ProfitRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 毛利记录 · 数据访问
 */
@Mapper
public interface ProfitRecordMapper extends BaseMapper<ProfitRecord> {
}
