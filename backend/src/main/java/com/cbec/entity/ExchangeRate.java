package com.cbec.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 汇率：多币种对人民币汇率
 * 表：exchange_rate
 */
@Data
@TableName("exchange_rate")
public class ExchangeRate {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 币种 */
    private String currency;

    /** 币种名称 */
    private String currencyName;

    /** 对人民币汇率 */
    private BigDecimal rate;

    /** 生效日期 */
    private LocalDate effectiveDate;

    /** 数据来源 */
    private String source;

    /** 1 生效中 0 已失效 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;
}
