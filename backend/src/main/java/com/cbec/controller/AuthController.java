package com.cbec.controller;

import com.cbec.common.JwtUtil;
import com.cbec.common.Result;
import com.cbec.service.AuthService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 认证：登录、退出、资料、密码、菜单
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Resource
    private AuthService authService;
    @Resource
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        // 先按账号查一次拿不到 id，用占位 token 再签（AuthService 内校验后回填）
        Map<String, Object> data = authService.login(username, password, "pending");
        Map<String, Object> user = (Map<String, Object>) data.get("userInfo");
        String token = jwtUtil.create((Long) user.get("id"), (String) user.get("username"),
                (String) user.get("realName"), (String) user.get("roleCode"));
        data.put("token", token);
        return Result.ok(data);
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.ok();
    }

    @GetMapping("/health")
    public Result<String> health() {
        return Result.ok("ok");
    }

    @GetMapping("/profile")
    public Result<Map<String, Object>> profile() {
        return Result.ok(authService.profile());
    }

    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody Map<String, String> body) {
        authService.updateProfile(body.get("realName"), body.get("phone"), body.get("avatar"));
        return Result.ok();
    }

    @PutMapping("/password")
    public Result<Void> password(@RequestBody Map<String, String> body) {
        authService.changePassword(body.get("oldPassword"), body.get("newPassword"));
        return Result.ok();
    }

    @GetMapping("/menus")
    public Result<java.util.List<Map<String, Object>>> menus() {
        return Result.ok(authService.menus(authService.current().getRoleCode()));
    }
}
