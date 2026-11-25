package com.cbec.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 客服工单：退款、纠纷、咨询、物流异常
 * 表：service_ticket
 */
@Data
@TableName("service_ticket")
public class ServiceTicket {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联订单 ID */
    private Long orderId;

    /** 工单号 */
    private String ticketNo;

    /** 1 咨询 2 退款 3 纠纷 4 物流异常 */
    private Integer type;

    /** 问题描述 */
    private String content;

    /** 处理人 */
    private Long handlerId;

    /** 处理结果 */
    private String result;

    /** 0 待处理 1 处理中 2 已关闭 */
    private Integer status;

    /** 关闭时间 */
    private LocalDateTime closeTime;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 逻辑删除：0 未删 1 已删 */
    @TableLogic
    private Integer deleted;
}
