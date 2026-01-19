package com.jerry.auth.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 认证模块配置属性
 * 
 * @author Common Auth
 * @date 2026-01-15
 */
@ConfigurationProperties(prefix = "auth")
@Data
public class AuthProperties {

    /**
     * 是否启用认证模块
     */
    private boolean enabled = true;

    /**
     * JWT 密钥（至少 256 位）
     * 生产环境必须通过环境变量配置
     */
    private String jwtSecret = "default-secret-key-please-change-in-production-environment-256-bits";

    /**
     * JWT 过期时间（毫秒）
     * 默认 7 天
     */
    private long jwtExpiration = 7 * 24 * 60 * 60 * 1000L;

    /**
     * 需要拦截的路径
     * 默认拦截所有路径
     */
    private List<String> interceptPaths = new ArrayList<>(Arrays.asList("/**"));

    /**
     * 排除的路径（不需要认证）
     * 默认排除 /auth/** 和 /public/**
     */
    private List<String> excludePaths = new ArrayList<>(Arrays.asList(
            "/auth/**",
            "/public/**",
            "/error"
    ));

    /**
     * Token Header 名称
     * 默认 Authorization
     */
    private String tokenHeader = "Authorization";

    /**
     * Token 前缀
     * 默认 "Bearer "
     */
    private String tokenPrefix = "Bearer ";

    /**
     * 是否在 Token 校验失败时返回详细错误信息
     * 生产环境建议设置为 false
     */
    private boolean detailedErrorMessage = true;

    /**
     * 是否启用权限检查
     * 如果启用，需要实现 UserRoleProvider 接口
     */
    private boolean permissionEnabled = false;

    /**
     * 是否启用用户信息缓存
     * 如果启用，需要实现 UserInfoProvider 接口
     */
    private boolean userCacheEnabled = false;

    /**
     * 是否启用登录日志
     */
    private boolean loginLogEnabled = false;
}

