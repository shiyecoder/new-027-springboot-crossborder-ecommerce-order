package com.cbec.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cbec.entity.SysOperationLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 操作日志 · 数据访问
 */
@Mapper
public interface SysOperationLogMapper extends BaseMapper<SysOperationLog> {
}
