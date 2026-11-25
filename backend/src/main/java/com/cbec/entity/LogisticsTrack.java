package com.cbec.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 物流轨迹：运单轨迹明细
 * 表：logistics_track
 */
@Data
@TableName("logistics_track")
public class LogisticsTrack {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 物流单 ID */
    private Long logisticsId;

    /** 轨迹时间 */
    private LocalDateTime trackTime;

    /** 地点 */
    private String location;

    /** 轨迹描述 */
    private String description;

    /** 创建时间 */
    private LocalDateTime createTime;
}
