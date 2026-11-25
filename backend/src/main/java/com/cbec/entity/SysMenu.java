package com.cbec.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 菜单表：菜单与路由，前端侧栏按角色下发
 * 表：sys_menu
 */
@Data
@TableName("sys_menu")
public class SysMenu {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 父级 ID，0 为顶级 */
    private Long parentId;

    /** 菜单名称 */
    private String name;

    /** 路由地址 */
    private String path;

    /** 图标标识 */
    private String icon;

    /** 排序号 */
    private Integer sort;

    /** 1 目录 2 菜单 */
    private Integer type;

    /** 创建时间 */
    private LocalDateTime createTime;
}
