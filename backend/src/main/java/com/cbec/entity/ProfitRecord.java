package com.cbec.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 毛利记录：按订单核算的毛利
 * 表：profit_record
 */
@Data
@TableName("profit_record")
public class ProfitRecord {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单 ID */
    private Long orderId;

    /** 店铺 ID */
    private Long shopId;

    /** 收入（人民币） */
    private BigDecimal revenue;

    /** 采购成本 */
    private BigDecimal cost;

    /** 头程运费 */
    private BigDecimal freight;

    /** 毛利 */
    private BigDecimal profit;

    /** 毛利率（%） */
    private BigDecimal profitRate;

    /** 归属月份 */
    private String settleMonth;

    /** 创建时间 */
    private LocalDateTime createTime;
}
