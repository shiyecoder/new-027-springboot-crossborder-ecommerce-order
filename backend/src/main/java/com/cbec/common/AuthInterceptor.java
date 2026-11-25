package com.cbec.common;

import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 鉴权拦截器
 * 1) 解析 Authorization: Bearer &lt;token&gt; 写入 LoginUser
 * 2) 按路径前缀校验角色：未登录 401，角色不符 403
 *
 * 前缀与角色（需求文档 1.3）：
 *   /api/admin/**     平台管理员
 *   /api/operator/**  运营
 *   /api/service/**   客服
 *   /api/declarant/** 报关员
 *   /api/finance/**   财务
 * 多角色共用的接口（/api/order、/api/declaration、/api/ticket 等）不做前缀校验，
 * 由 Controller / Service 用 Guard 显式判断，避免「客服能审报关单」这类越权。
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Resource
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            write(response, 401, "未登录或登录已过期");
            return false;
        }
        LoginUser user;
        try {
            Claims c = jwtUtil.parse(token.substring(7));
            user = new LoginUser();
            user.setUserId(Long.valueOf(c.getSubject()));
            user.setUsername((String) c.get("username"));
            user.setRealName((String) c.get("realName"));
            user.setRoleCode((String) c.get("role"));
            LoginUser.set(user);
        } catch (Exception e) {
            write(response, 401, "登录令牌无效，请重新登录");
            return false;
        }
        String uri = request.getRequestURI();
        String role = user.getRoleCode();
        boolean admin = "ADMIN".equals(role);
        if (uri.startsWith("/api/admin/") && !admin) {
            return deny(response, "无权限访问平台管理接口");
        }
        if (uri.startsWith("/api/operator/") && !("OPERATOR".equals(role) || admin)) {
            return deny(response, "无权限访问运营接口");
        }
        if (uri.startsWith("/api/service/") && !("SERVICE".equals(role) || admin)) {
            return deny(response, "无权限访问客服接口");
        }
        if (uri.startsWith("/api/declarant/") && !("DECLARANT".equals(role) || admin)) {
            return deny(response, "无权限访问报关接口");
        }
        if (uri.startsWith("/api/finance/") && !("FINANCE".equals(role) || admin)) {
            return deny(response, "无权限访问财务接口");
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        LoginUser.clear();
    }

    private boolean deny(HttpServletResponse response, String msg) throws IOException {
        write(response, 403, msg);
        return false;
    }

    private void write(HttpServletResponse response, int code, String msg) throws IOException {
        response.setStatus(code);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":" + code + ",\"message\":\"" + msg + "\",\"data\":null}");
    }
}
