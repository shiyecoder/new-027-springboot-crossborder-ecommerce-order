package com.cbec.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cbec.common.BizException;
import com.cbec.common.LoginUser;
import com.cbec.common.PageResult;
import com.cbec.common.Params;
import com.cbec.entity.*;
import com.cbec.mapper.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 后台管理：用户、角色、菜单、公告、操作日志
 */
@Service
public class AdminService {

    /** 菜单管理本身不参与分配：避免把角色自己锁死 */
    public static final long MENU_MANAGE_ID = 53L;

    @Resource
    private SysUserMapper userMapper;
    @Resource
    private SysRoleMapper roleMapper;
    @Resource
    private SysMenuMapper menuMapper;
    @Resource
    private SysRoleMenuMapper roleMenuMapper;
    @Resource
    private SysNoticeMapper noticeMapper;
    @Resource
    private SysOperationLogMapper logMapper;
    @Resource
    private AuthService authService;

    /* ---------------- 用户 ---------------- */
    public PageResult<Map<String, Object>> users(Map<String, Object> q) {
        LambdaQueryWrapper<SysUser> w = new LambdaQueryWrapper<>();
        String roleCode = Params.str(q, "roleCode");
        Integer status = Params.integer(q, "status");
        String keyword = Params.str(q, "keyword");
        if (roleCode != null) {
            w.eq(SysUser::getRoleCode, roleCode);
        }
        if (status != null) {
            w.eq(SysUser::getStatus, status);
        }
        if (keyword != null) {
            w.and(x -> x.like(SysUser::getUsername, keyword).or().like(SysUser::getRealName, keyword));
        }
        w.orderByAsc(SysUser::getId);
        Page<SysUser> p = userMapper.selectPage(new Page<>(Params.page(q), Params.size(q)), w);
        List<Map<String, Object>> rows = p.getRecords().stream().map(u -> {
            Map<String, Object> m = authService.brief(u);
            m.put("status", u.getStatus());
            m.put("createTime", u.getCreateTime());
            return m;
        }).collect(Collectors.toList());
        return PageResult.of(rows, p.getTotal(), p.getCurrent(), p.getSize());
    }

    public void saveUser(SysUser u) {
        if (u.getUsername() == null || u.getUsername().isBlank()) {
            throw BizException.badRequest("登录账号必填");
        }
        Long dup = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, u.getUsername()));
        if (dup != null && dup > 0) {
            throw BizException.conflict("登录账号已存在");
        }
        String raw = u.getPassword() == null || u.getPassword().isBlank() ? "123456" : u.getPassword();
        u.setPassword(authService.encode(raw));
        u.setStatus(u.getStatus() == null ? 1 : u.getStatus());
        u.setAvatar(u.getAvatar() == null ? "/uploads/seed/avatar/01.jpg" : u.getAvatar());
        u.setCreateTime(LocalDateTime.now());
        userMapper.insert(u);
    }

    public void updateUser(Long id, SysUser u) {
        SysUser old = userMapper.selectById(id);
        if (old == null) {
            throw BizException.notFound("用户不存在");
        }
        u.setId(id);
        u.setPassword(null);
        u.setUsername(null);
        userMapper.updateById(u);
    }

    public void resetPassword(Long id) {
        SysUser u = userMapper.selectById(id);
        if (u == null) {
            throw BizException.notFound("用户不存在");
        }
        SysUser upd = new SysUser();
        upd.setId(id);
        upd.setPassword(authService.encode("123456"));
        userMapper.updateById(upd);
    }

    /* ---------------- 角色与菜单 ---------------- */
    public List<Map<String, Object>> roles() {
        List<SysRole> roles = roleMapper.selectList(new LambdaQueryWrapper<SysRole>().orderByAsc(SysRole::getId));
        List<Map<String, Object>> list = new ArrayList<>();
        for (SysRole r : roles) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", r.getId());
            m.put("code", r.getCode());
            m.put("name", r.getName());
            m.put("remark", r.getRemark());
            List<Long> menuIds = roleMenuMapper.selectList(new LambdaQueryWrapper<SysRoleMenu>()
                            .eq(SysRoleMenu::getRoleId, r.getId()))
                    .stream().map(SysRoleMenu::getMenuId).collect(Collectors.toList());
            m.put("menuIds", menuIds);
            m.put("userCount", userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                    .eq(SysUser::getRoleCode, r.getCode())));
            list.add(m);
        }
        return list;
    }

    /** 分配菜单：过滤掉「菜单管理」，防止角色把自己锁死 */
    @Transactional
    public void assignMenus(Long roleId, List<Long> menuIds) {
        SysRole role = roleMapper.selectById(roleId);
        if (role == null) {
            throw BizException.notFound("角色不存在");
        }
        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, roleId));
        if (menuIds == null) {
            return;
        }
        for (Long mid : menuIds) {
            if (mid == null || mid == MENU_MANAGE_ID) {
                continue;
            }
            SysRoleMenu rm = new SysRoleMenu();
            rm.setRoleId(roleId);
            rm.setMenuId(mid);
            rm.setCreateTime(LocalDateTime.now());
            roleMenuMapper.insert(rm);
        }
    }

    public List<SysMenu> menuList() {
        return menuMapper.selectList(new LambdaQueryWrapper<SysMenu>().orderByAsc(SysMenu::getSort));
    }

    /** 菜单树（后台菜单管理与分配菜单共用） */
    public List<Map<String, Object>> menuTree(boolean excludeMenuManage) {
        List<SysMenu> all = menuList();
        Map<Long, List<SysMenu>> byParent = all.stream()
                .collect(Collectors.groupingBy(m -> m.getParentId() == null ? 0L : m.getParentId()));
        List<Map<String, Object>> roots = new ArrayList<>();
        for (SysMenu m : byParent.getOrDefault(0L, Collections.emptyList())) {
            if (excludeMenuManage && m.getId() == MENU_MANAGE_ID) {
                continue;
            }
            Map<String, Object> node = node(m);
            List<Map<String, Object>> kids = new ArrayList<>();
            for (SysMenu c : byParent.getOrDefault(m.getId(), Collections.emptyList())) {
                if (excludeMenuManage && c.getId() == MENU_MANAGE_ID) {
                    continue;
                }
                kids.add(node(c));
            }
            node.put("children", kids);
            roots.add(node);
        }
        return roots;
    }

    private Map<String, Object> node(SysMenu m) {
        Map<String, Object> n = new LinkedHashMap<>();
        n.put("id", m.getId());
        n.put("parentId", m.getParentId());
        n.put("name", m.getName());
        n.put("path", m.getPath());
        n.put("icon", m.getIcon());
        n.put("sort", m.getSort());
        n.put("type", m.getType());
        return n;
    }

    /* ---------------- 公告 ---------------- */
    public PageResult<SysNotice> notices(Map<String, Object> q) {
        LambdaQueryWrapper<SysNotice> w = new LambdaQueryWrapper<>();
        Integer status = Params.integer(q, "publishStatus");
        String role = Params.str(q, "targetRole");
        if (status != null) {
            w.eq(SysNotice::getPublishStatus, status);
        }
        if (role != null) {
            w.eq(SysNotice::getTargetRole, role);
        }
        w.orderByDesc(SysNotice::getCreateTime);
        return PageResult.of(noticeMapper.selectPage(new Page<>(Params.page(q), Params.size(q)), w));
    }

    /** 当前登录人能看到的公告（按角色定向 + 全体） */
    public List<SysNotice> myNotices() {
        String role = LoginUser.role();
        return noticeMapper.selectList(new LambdaQueryWrapper<SysNotice>()
                .eq(SysNotice::getPublishStatus, 1)
                .and(x -> x.isNull(SysNotice::getTargetRole).or().eq(SysNotice::getTargetRole, role))
                .orderByDesc(SysNotice::getPublishAt));
    }

    public void saveNotice(SysNotice n) {
        if (n.getTitle() == null || n.getContent() == null) {
            throw BizException.badRequest("标题与正文必填");
        }
        n.setCreateBy(LoginUser.id());
        n.setCreateTime(LocalDateTime.now());
        if (n.getPublishStatus() == null) {
            n.setPublishStatus(0);
        }
        if (n.getPublishStatus() == 1) {
            n.setPublishAt(LocalDateTime.now());
        }
        noticeMapper.insert(n);
    }

    public void updateNotice(Long id, SysNotice n) {
        if (noticeMapper.selectById(id) == null) {
            throw BizException.notFound("公告不存在");
        }
        n.setId(id);
        if (n.getPublishStatus() != null && n.getPublishStatus() == 1) {
            n.setPublishAt(LocalDateTime.now());
        }
        noticeMapper.updateById(n);
    }

    /* ---------------- 操作日志 ---------------- */
    public PageResult<Map<String, Object>> logs(Map<String, Object> q) {
        LambdaQueryWrapper<SysOperationLog> w = new LambdaQueryWrapper<>();
        String module = Params.str(q, "module");
        if (module != null) {
            w.eq(SysOperationLog::getModule, module);
        }
        w.orderByDesc(SysOperationLog::getCreateTime);
        Page<SysOperationLog> p = logMapper.selectPage(new Page<>(Params.page(q), Params.size(q)), w);
        Map<Long, String> users = userMapper.selectList(null).stream()
                .collect(Collectors.toMap(SysUser::getId, SysUser::getUsername, (a, b) -> a));
        List<Map<String, Object>> rows = p.getRecords().stream().map(l -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", l.getId());
            m.put("operatorName", l.getOperatorId() == null ? "系统"
                    : users.getOrDefault(l.getOperatorId(), "—"));
            m.put("module", l.getModule());
            m.put("action", l.getAction());
            m.put("requestUri", l.getRequestUri());
            m.put("requestMethod", l.getRequestMethod());
            m.put("params", l.getParams());
            m.put("ip", l.getIp());
            m.put("costMs", l.getCostMs());
            m.put("createTime", l.getCreateTime());
            return m;
        }).collect(Collectors.toList());
        return PageResult.of(rows, p.getTotal(), p.getCurrent(), p.getSize());
    }
}
