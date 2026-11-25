package com.cbec.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cbec.entity.ServiceTicket;
import org.apache.ibatis.annotations.Mapper;

/**
 * 客服工单 · 数据访问
 */
@Mapper
public interface ServiceTicketMapper extends BaseMapper<ServiceTicket> {
}
