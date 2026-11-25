package com.cbec.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 品名库：中英文品名与 HS 编码映射
 * 表：goods_dict
 */
@Data
@TableName("goods_dict")
public class GoodsDict {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 中文品名 */
    private String nameCn;

    /** 英文品名 */
    private String nameEn;

    /** HS 编码 */
    private String hsCode;

    /** 品类 */
    private String category;

    /** 默认申报比例（%） */
    private BigDecimal declaredRatio;

    /** 商品主图 */
    private String coverImage;

    /** 参考单价 */
    private BigDecimal unitPrice;

    /** 参考币种 */
    private String currency;

    /** 监管条件 */
    private String hsCondition;

    /** 1 启用 0 停用 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 逻辑删除：0 未删 1 已删 */
    @TableLogic
    private Integer deleted;
}
