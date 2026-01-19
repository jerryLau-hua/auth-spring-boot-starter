package com.jerry.auth.config;

import com.jerry.auth.constants.AuthConstants;
import com.jerry.auth.interceptor.AuthInterceptor;
import com.jerry.auth.interceptor.PermissionInterceptor;
import com.jerry.auth.properties.AuthProperties;
import com.jerry.auth.provider.UserInfoProvider;
import com.jerry.auth.provider.UserRoleProvider;
import com.jerry.auth.utils.JwtUtil;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 认证模块自动配置
 * 
 * @author Common Auth
 * @date 2026-01-15
 */
@Configuration
@EnableConfigurationProperties(AuthProperties.class)
@ConditionalOnProperty(prefix = "auth", name = "enabled", havingValue = "true", matchIfMissing = true)
@Slf4j
public class AuthAutoConfiguration implements WebMvcConfigurer {

    private final AuthProperties authProperties;

    @Autowired(required = false)
    private UserInfoProvider userInfoProvider;

    @Autowired(required = false)
    private UserRoleProvider userRoleProvider;

    public AuthAutoConfiguration(AuthProperties authProperties) {
        this.authProperties = authProperties;
    }

    /**
     * 启动时验证配置
     */
    @PostConstruct
    public void validateConfiguration() {
        log.info("========================================");
        log.info("Auth Spring Boot Starter 自动配置已启用");
        log.info("拦截路径: {}", authProperties.getInterceptPaths());
        log.info("排除路径: {}", authProperties.getExcludePaths());
        log.info("权限检查: {}", authProperties.isPermissionEnabled() ? "启用" : "禁用");
        log.info("用户缓存: {}", authProperties.isUserCacheEnabled() ? "启用" : "禁用");
        
        // 验证 JWT 密钥
        validateJwtSecret();
        
        log.info("========================================");
    }

    /**
     * 验证 JWT 密钥配置
     */
    private void validateJwtSecret() {
        String secret = authProperties.getJwtSecret();
        
        // 检查是否为默认密钥
        if (AuthConstants.DEFAULT_SECRET_KEY.equals(secret)) {
            log.error("========================================");
            log.error("SECURITY WARNING: 使用默认 JWT 密钥！");
            log.error("生产环境必须通过以下方式之一配置密钥：");
            log.error("  1. 环境变量: JWT_SECRET=your-secret-key");
            log.error("  2. 配置文件: auth.jwt-secret=your-secret-key");
            log.error("========================================");
            
            throw new IllegalStateException(
                "JWT 密钥未配置！生产环境禁止使用默认密钥。" +
                "请通过 auth.jwt-secret 或环境变量 JWT_SECRET 设置至少 256 位的密钥。"
            );
        }
        
        // 检查密钥长度
        if (secret.length() < AuthConstants.MIN_SECRET_KEY_LENGTH) {
            log.warn("JWT 密钥长度不足 {} 字符，建议使用更长的密钥以提高安全性", 
                    AuthConstants.MIN_SECRET_KEY_LENGTH);
        }
        
        log.info("JWT 密钥验证通过");
    }

    /**
     * 注册 JwtUtil Bean
     */
    @Bean
    public JwtUtil jwtUtil() {
        return new JwtUtil(authProperties.getJwtSecret(), authProperties.getJwtExpiration());
    }

    /**
     * 注册 AuthInterceptor Bean
     */
    @Bean
    public AuthInterceptor authInterceptor(JwtUtil jwtUtil) {
        return new AuthInterceptor(jwtUtil, authProperties, userInfoProvider);
    }

    /**
     * 注册 PermissionInterceptor Bean
     * 只有在启用权限检查且存在 UserRoleProvider 时才注册
     */
    @Bean
    @ConditionalOnProperty(prefix = "auth", name = "permission-enabled", havingValue = "true")
    @ConditionalOnBean(UserRoleProvider.class)
    public PermissionInterceptor permissionInterceptor() {
        log.info("权限拦截器已启用");
        return new PermissionInterceptor(userRoleProvider);
    }

    /**
     * 注册 LoginEventPublisher Bean
     * 只有在启用登录日志时才注册
     */
    @Bean
    @ConditionalOnProperty(prefix = "auth", name = "login-log-enabled", havingValue = "true")
    public com.jerry.auth.event.LoginEventPublisher loginEventPublisher(
            org.springframework.context.ApplicationEventPublisher eventPublisher) {
        log.info("登录事件发布器已启用");
        return new com.jerry.auth.event.LoginEventPublisher(eventPublisher);
    }

    /**
     * 注册拦截器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册认证拦截器
        registry.addInterceptor(authInterceptor(jwtUtil()))
                .addPathPatterns(authProperties.getInterceptPaths())
                .excludePathPatterns(authProperties.getExcludePaths())
                .order(AuthConstants.AUTH_INTERCEPTOR_ORDER);
        
        log.info("认证拦截器已注册");

        // 如果启用了权限检查，注册权限拦截器
        if (authProperties.isPermissionEnabled() && userRoleProvider != null) {
            registry.addInterceptor(permissionInterceptor())
                    .addPathPatterns(authProperties.getInterceptPaths())
                    .excludePathPatterns(authProperties.getExcludePaths())
                    .order(AuthConstants.PERMISSION_INTERCEPTOR_ORDER);
            
            log.info("权限拦截器已注册");
        }
    }
}
