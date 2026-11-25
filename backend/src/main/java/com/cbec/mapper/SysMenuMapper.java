package com.cbec.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cbec.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;

/**
 * 菜单表 · 数据访问
 */
@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenu> {
}
