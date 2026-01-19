package com.jerry.auth.utils;

/**
 * Token 用户信息持有者
 * 使用 ThreadLocal 存储当前请求的用户信息
 * 
 * @author Common Auth
 * @date 2026-01-15
 */
public class TokenHolder {

    private static final ThreadLocal<Long> USER_ID_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<Object> USER_HOLDER = new ThreadLocal<>();

    /**
     * 设置当前用户 ID
     */
    public static void setUserId(Long userId) {
        USER_ID_HOLDER.set(userId);
    }

    /**
     * 获取当前用户 ID
     */
    public static Long getUserId() {
        return USER_ID_HOLDER.get();
    }

    /**
     * 设置当前用户信息（可以是任意类型）
     */
    public static void setUser(Object user) {
        USER_HOLDER.set(user);
    }

    /**
     * 获取当前用户信息
     */
    @SuppressWarnings("unchecked")
    public static <T> T getUser() {
        return (T) USER_HOLDER.get();
    }

    /**
     * 清除当前线程的用户信息（请求结束后必须调用）
     */
    public static void clear() {
        USER_ID_HOLDER.remove();
        USER_HOLDER.remove();
    }
}
