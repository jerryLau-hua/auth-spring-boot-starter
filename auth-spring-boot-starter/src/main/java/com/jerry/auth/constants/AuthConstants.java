package com.jerry.auth.constants;

/**
 * 认证模块常量
 * 
 * @author Common Auth
 * @date 2026-01-15
 */
public class AuthConstants {
    
    /**
     * 拦截器优先级
     */
    public static final int AUTH_INTERCEPTOR_ORDER = 1;
    public static final int PERMISSION_INTERCEPTOR_ORDER = 2;
    
    /**
     * 密钥最小长度（字节）
     */
    public static final int MIN_SECRET_KEY_LENGTH = 32;
    
    /**
     * 默认密钥（仅用于开发环境）
     */
    public static final String DEFAULT_SECRET_KEY = "default-secret-key-please-change-in-production-environment-256-bits";
    
    /**
     * Token 日志掩码长度
     */
    public static final int TOKEN_LOG_MASK_LENGTH = 10;
    
    private AuthConstants() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
