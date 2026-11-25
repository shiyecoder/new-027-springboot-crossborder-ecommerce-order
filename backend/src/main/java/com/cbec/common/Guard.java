package com.cbec.common;

import java.util.Arrays;

/**
 * 角色守卫：共享接口用它在业务层显式校验角色，避免越权
 */
public final class Guard {

    private Guard() {
    }

    public static void require(String... roles) {
        String current = LoginUser.role();
        if (current == null) {
            throw new BizException(401, "未登录或登录已过期");
        }
        if (Arrays.asList(roles).contains(current)) {
            return;
        }
        throw new BizException(403, "当前角色无权执行该操作");
    }

    public static void requireOrAdmin(String role) {
        String current = LoginUser.role();
        if ("ADMIN".equals(current) || role.equals(current)) {
            return;
        }
        throw new BizException(403, "当前角色无权执行该操作");
    }

    public static boolean isAdmin() {
        return "ADMIN".equals(LoginUser.role());
    }
}
