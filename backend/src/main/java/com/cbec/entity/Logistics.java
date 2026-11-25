package com.cbec.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 物流单：发货与轨迹
 * 表：logistics
 */
@Data
@TableName("logistics")
public class Logistics {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单 ID */
    private Long orderId;

    /** 承运商 */
    private String carrier;

    /** 运单号 */
    private String trackingNo;

    /** 发货时间 */
    private LocalDateTime shipTime;

    /** 最新轨迹 */
    private String lastStatus;

    /** 轨迹更新时间 */
    private LocalDateTime lastUpdate;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 逻辑删除：0 未删 1 已删 */
    @TableLogic
    private Integer deleted;
}
