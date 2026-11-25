package com.cbec.controller;

import com.cbec.common.*;
import com.cbec.entity.SysNotice;
import com.cbec.entity.SysUser;
import com.cbec.service.AdminService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 平台管理：用户、角色、菜单、公告、日志
 * 路径前缀 /api/admin/** 由 AuthInterceptor 限定 ADMIN
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Resource
    private AdminService adminService;

    /* ---------------- 用户 ---------------- */
    @GetMapping("/users")
    public Result<PageResult<Map<String, Object>>> users(@RequestParam Map<String, Object> q) {
        return Result.ok(adminService.users(q));
    }

    @PostMapping("/users")
    @OpLog(module = "系统", action = "新增用户")
    public Result<Void> saveUser(@RequestBody SysUser user) {
        adminService.saveUser(user);
        return Result.ok();
    }

    @PutMapping("/users/{id}")
    @OpLog(module = "系统", action = "编辑用户")
    public Result<Void> updateUser(@PathVariable Long id, @RequestBody SysUser user) {
        adminService.updateUser(id, user);
        return Result.ok();
    }

    @PutMapping("/users/{id}/reset")
    @OpLog(module = "系统", action = "重置密码")
    public Result<Void> reset(@PathVariable Long id) {
        adminService.resetPassword(id);
        return Result.ok();
    }

    /* ---------------- 角色与菜单 ---------------- */
    @GetMapping("/roles")
    public Result<List<Map<String, Object>>> roles() {
        return Result.ok(adminService.roles());
    }

    @PutMapping("/roles/{id}/menus")
    @OpLog(module = "系统", action = "分配菜单")
    public Result<Void> assign(@PathVariable Long id, @RequestBody Map<String, List<Long>> body) {
        adminService.assignMenus(id, body.get("menuIds"));
        return Result.ok();
    }

    @GetMapping("/menus")
    public Result<List<?>> menus() {
        return Result.ok(adminService.menuList());
    }

    /** 分配菜单用的树：不含「菜单管理」 */
    @GetMapping("/menus/tree")
    public Result<List<Map<String, Object>>> menuTree() {
        return Result.ok(adminService.menuTree(true));
    }

    /* ---------------- 公告 ---------------- */
    @GetMapping("/notices")
    public Result<PageResult<SysNotice>> notices(@RequestParam Map<String, Object> q) {
        return Result.ok(adminService.notices(q));
    }

    @PostMapping("/notices")
    @OpLog(module = "系统", action = "发布公告")
    public Result<Void> saveNotice(@RequestBody SysNotice notice) {
        adminService.saveNotice(notice);
        return Result.ok();
    }

    @PutMapping("/notices/{id}")
    @OpLog(module = "系统", action = "编辑公告")
    public Result<Void> updateNotice(@PathVariable Long id, @RequestBody SysNotice notice) {
        adminService.updateNotice(id, notice);
        return Result.ok();
    }

    /* ---------------- 日志 ---------------- */
    @GetMapping("/logs")
    public Result<PageResult<Map<String, Object>>> logs(@RequestParam Map<String, Object> q) {
        return Result.ok(adminService.logs(q));
    }
}
