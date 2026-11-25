package com.cbec.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cbec.entity.SysNotice;
import org.apache.ibatis.annotations.Mapper;

/**
 * 公告表 · 数据访问
 */
@Mapper
public interface SysNoticeMapper extends BaseMapper<SysNotice> {
}
