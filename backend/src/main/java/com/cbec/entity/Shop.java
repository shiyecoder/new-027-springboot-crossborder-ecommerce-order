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
 * 平台店铺：多平台账号与授权
 * 表：shop
 */
@Data
@TableName("shop")
public class Shop {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 平台：Amazon/Shopee/TikTok */
    private String platform;

    /** 店铺名 */
    private String shopName;

    /** 平台卖家 ID */
    private String sellerId;

    /** 站点国家 */
    private String country;

    /** 0 未授权 1 已授权 2 已过期 */
    private Integer authStatus;

    /** 授权到期日 */
    private LocalDate authExpireAt;

    /** 店铺 Logo */
    private String logo;

    /** 最近同步时间 */
    private LocalDateTime lastSyncAt;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 逻辑删除：0 未删 1 已删 */
    @TableLogic
    private Integer deleted;
}
