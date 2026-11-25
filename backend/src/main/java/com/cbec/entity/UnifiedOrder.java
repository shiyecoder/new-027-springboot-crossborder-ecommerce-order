package com.cbec.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 统一订单：多平台订单归一化结构
 * 表：unified_order
 */
@Data
@TableName("unified_order")
public class UnifiedOrder {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 平台订单号 */
    private String platformOrderNo;

    /** 店铺 ID */
    private Long shopId;

    /** 买家 */
    private String buyerName;

    /** 目的国 */
    private String country;

    /** 订单金额 */
    private BigDecimal amount;

    /** 币种 */
    private String currency;

    /** 0 待处理 1 已发货 2 已签收 3 退款中 4 已退款 */
    private Integer status;

    /** 商品明细 JSON */
    private String items;

    /** 订单首图 */
    private String coverImage;

    /** 头程运费（人民币） */
    private BigDecimal freight;

    /** 支付时间 */
    private LocalDateTime payTime;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 逻辑删除：0 未删 1 已删 */
    @TableLogic
    private Integer deleted;
}
