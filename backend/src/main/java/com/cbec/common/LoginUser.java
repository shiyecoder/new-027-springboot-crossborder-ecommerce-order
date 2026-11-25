package com.cbec.common;

import lombok.Data;

/**
 * 当前登录人（ThreadLocal），由 AuthInterceptor 写入、请求结束清理
 */
@Data
public class LoginUser {

    private Long userId;
    private String username;
    private String realName;
    private String roleCode;

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }

    public static Long id() {
        LoginUser u = HOLDER.get();
        return u == null ? null : u.getUserId();
    }

    public static String role() {
        LoginUser u = HOLDER.get();
        return u == null ? null : u.getRoleCode();
    }
}
