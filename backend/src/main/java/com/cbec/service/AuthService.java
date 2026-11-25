package com.cbec.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cbec.common.BizException;
import com.cbec.common.LoginUser;
import com.cbec.entity.*;
import com.cbec.mapper.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 认证与账号：登录、当前用户、菜单、改资料、改密码
 */
@Service
public class AuthService {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Resource
    private SysUserMapper userMapper;
    @Resource
    private SysRoleMapper roleMapper;
    @Resource
    private SysMenuMapper menuMapper;
    @Resource
    private SysRoleMenuMapper roleMenuMapper;

    /** 登录：校验账号密码与启用状态，返回 token / 用户 / 权限 / 菜单 */
    public Map<String, Object> login(String username, String password, String token) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw BizException.badRequest("账号与密码不能为空");
        }
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username.trim()));
        if (user == null || !encoder.matches(password, user.getPassword())) {
            throw new BizException(401, "账号或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BizException(403, "账号已被禁用，请联系管理员");
        }
        SysUser update = new SysUser();
        update.setId(user.getId());
        update.setLastLoginAt(LocalDateTime.now());
        userMapper.updateById(update);

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userInfo", brief(user));
        data.put("permissions", permissions(user.getRoleCode()));
        data.put("menus", menus(user.getRoleCode()));
        return data;
    }

    public Map<String, Object> brief(SysUser u) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", u.getId());
        m.put("username", u.getUsername());
        m.put("realName", u.getRealName());
        m.put("phone", u.getPhone());
        m.put("avatar", u.getAvatar());
        m.put("roleCode", u.getRoleCode());
        m.put("roleName", roleName(u.getRoleCode()));
        m.put("lastLoginAt", u.getLastLoginAt());
        return m;
    }

    public String roleName(String code) {
        SysRole r = roleMapper.selectOne(new LambdaQueryWrapper<SysRole>().eq(SysRole::getCode, code));
        return r == null ? code : r.getName();
    }

    public List<String> permissions(String roleCode) {
        SysRole r = roleMapper.selectOne(new LambdaQueryWrapper<SysRole>().eq(SysRole::getCode, roleCode));
        if (r == null || r.getPermissions() == null) {
            return Collections.emptyList();
        }
        try {
            return com.alibaba.fastjson2.JSON.parseArray(r.getPermissions(), String.class);
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    /** 按角色下发菜单树（菜单管理 53 不参与下发：避免角色自锁） */
    public List<Map<String, Object>> menus(String roleCode) {
        SysRole role = roleMapper.selectOne(new LambdaQueryWrapper<SysRole>().eq(SysRole::getCode, roleCode));
        if (role == null) {
            return Collections.emptyList();
        }
        List<Long> ids = roleMenuMapper.selectList(new LambdaQueryWrapper<SysRoleMenu>()
                        .eq(SysRoleMenu::getRoleId, role.getId()))
                .stream().map(SysRoleMenu::getMenuId).collect(Collectors.toList());
        if (ids.isEmpty()) {
            return Collections.emptyList();
        }
        List<SysMenu> all = menuMapper.selectList(new LambdaQueryWrapper<SysMenu>()
                .in(SysMenu::getId, ids).orderByAsc(SysMenu::getSort));
        Map<Long, List<SysMenu>> byParent = all.stream()
                .collect(Collectors.groupingBy(m -> m.getParentId() == null ? 0L : m.getParentId()));
        List<Map<String, Object>> roots = new ArrayList<>();
        for (SysMenu m : byParent.getOrDefault(0L, Collections.emptyList())) {
            Map<String, Object> node = new LinkedHashMap<>();
            node.put("id", m.getId());
            node.put("name", m.getName());
            node.put("path", m.getPath());
            node.put("icon", m.getIcon());
            List<Map<String, Object>> kids = new ArrayList<>();
            for (SysMenu c : byParent.getOrDefault(m.getId(), Collections.emptyList())) {
                Map<String, Object> child = new LinkedHashMap<>();
                child.put("id", c.getId());
                child.put("name", c.getName());
                child.put("path", c.getPath());
                child.put("icon", c.getIcon());
                kids.add(child);
            }
            node.put("children", kids);
            roots.add(node);
        }
        return roots;
    }

    public SysUser current() {
        Long id = LoginUser.id();
        if (id == null) {
            throw new BizException(401, "未登录或登录已过期");
        }
        SysUser u = userMapper.selectById(id);
        if (u == null) {
            throw new BizException(401, "账号不存在");
        }
        return u;
    }

    public Map<String, Object> profile() {
        SysUser u = current();
        Map<String, Object> m = brief(u);
        m.put("permissions", permissions(u.getRoleCode()));
        m.put("menus", menus(u.getRoleCode()));
        return m;
    }

    /** 修改资料：只允许改自己的姓名、手机、头像 */
    public void updateProfile(String realName, String phone, String avatar) {
        SysUser u = current();
        SysUser upd = new SysUser();
        upd.setId(u.getId());
        if (realName != null && !realName.isBlank()) {
            upd.setRealName(realName.trim());
        }
        if (phone != null) {
            upd.setPhone(phone.trim());
        }
        if (avatar != null && !avatar.isBlank()) {
            upd.setAvatar(avatar);
        }
        userMapper.updateById(upd);
    }

    public void changePassword(String oldPwd, String newPwd) {
        SysUser u = current();
        if (oldPwd == null || !encoder.matches(oldPwd, u.getPassword())) {
            throw BizException.badRequest("原密码不正确");
        }
        if (newPwd == null || newPwd.length() < 6 || newPwd.length() > 20) {
            throw BizException.badRequest("新密码长度需为 6-20 位");
        }
        if (!newPwd.matches(".*[A-Za-z].*") || !newPwd.matches(".*\\d.*")) {
            throw BizException.badRequest("新密码需同时包含字母与数字");
        }
        SysUser upd = new SysUser();
        upd.setId(u.getId());
        upd.setPassword(encoder.encode(newPwd));
        userMapper.updateById(upd);
    }

    public String encode(String raw) {
        return encoder.encode(raw);
    }
}
