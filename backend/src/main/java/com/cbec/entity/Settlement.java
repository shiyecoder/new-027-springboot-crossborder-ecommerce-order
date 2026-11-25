package com.cbec.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 结算对账：平台结算单与系统订单核对
 * 表：settlement
 */
@Data
@TableName("settlement")
public class Settlement {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 店铺 ID */
    private Long shopId;

    /** 结算单号 */
    private String settleNo;

    /** 结算月份 yyyy-MM */
    private String period;

    /** 币种 */
    private String currency;

    /** 平台结算额 */
    private BigDecimal platformAmount;

    /** 系统订单额 */
    private BigDecimal systemAmount;

    /** 差异额 */
    private BigDecimal diffAmount;

    /** 0 待核对 1 已对平 2 有差异 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 逻辑删除：0 未删 1 已删 */
    @TableLogic
    private Integer deleted;
}
