package com.cbec.common;

import java.util.Map;

/**
 * 查询参数工具：统一 page/size 口径（page 从 1 开始，size 上限 100）
 */
public final class Params {

    private Params() {
    }

    public static long page(Map<String, Object> q) {
        long p = toLong(q.get("page"), 1);
        return p < 1 ? 1 : p;
    }

    public static long size(Map<String, Object> q) {
        long s = toLong(q.get("size"), 10);
        if (s < 1) {
            s = 10;
        }
        return Math.min(s, 100);
    }

    public static String str(Map<String, Object> q, String key) {
        Object v = q.get(key);
        if (v == null) {
            return null;
        }
        String s = String.valueOf(v).trim();
        return s.isEmpty() ? null : s;
    }

    public static Long lng(Map<String, Object> q, String key) {
        String s = str(q, key);
        if (s == null) {
            return null;
        }
        try {
            return Long.valueOf(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Integer integer(Map<String, Object> q, String key) {
        String s = str(q, key);
        if (s == null) {
            return null;
        }
        try {
            return Integer.valueOf(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static long toLong(Object v, long def) {
        if (v == null) {
            return def;
        }
        try {
            return Long.parseLong(String.valueOf(v));
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
