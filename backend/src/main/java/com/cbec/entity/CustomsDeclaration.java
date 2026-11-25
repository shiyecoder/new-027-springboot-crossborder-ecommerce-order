package com.cbec.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 报关资料：一单一份，含 HS 编码与申报价值
 * 表：customs_declaration
 */
@Data
@TableName("customs_declaration")
public class CustomsDeclaration {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单 ID */
    private Long orderId;

    /** 报关单号 */
    private String declNo;

    /** HS 编码 */
    private String hsCode;

    /** 申报价值 */
    private BigDecimal declaredValue;

    /** 中文品名 */
    private String goodsNameCn;

    /** 英文品名 */
    private String goodsNameEn;

    /** 重量 kg */
    private BigDecimal weight;

    /** 0 待审 1 已通过 2 已驳回 */
    private Integer status;

    /** 审核人 */
    private Long auditBy;

    /** 审核时间 */
    private LocalDateTime auditTime;

    /** 审核意见 */
    private String auditRemark;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 逻辑删除：0 未删 1 已删 */
    @TableLogic
    private Integer deleted;
}
