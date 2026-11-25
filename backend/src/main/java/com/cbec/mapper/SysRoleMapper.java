package com.cbec.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cbec.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * 角色表 · 数据访问
 */
@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {
}
