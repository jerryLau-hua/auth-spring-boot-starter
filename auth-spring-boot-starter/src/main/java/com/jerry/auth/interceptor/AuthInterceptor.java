package com.jerry.auth.interceptor;

import com.jerry.auth.constants.AuthConstants;
import com.jerry.auth.exception.TokenException;
import com.jerry.auth.properties.AuthProperties;
import com.jerry.auth.provider.UserInfoProvider;
import com.jerry.auth.utils.JwtUtil;
import com.jerry.auth.utils.TokenHolder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 认证拦截器
 * 拦截所有需要登录的接口，校验 JWT Token
 * 
 * @author Common Auth
 * @date 2026-01-15
 */
@Slf4j
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final AuthProperties authProperties;
    private final UserInfoProvider userInfoProvider;  // 可选

    public AuthInterceptor(JwtUtil jwtUtil, AuthProperties authProperties) {
        this(jwtUtil, authProperties, null);
    }

    public AuthInterceptor(JwtUtil jwtUtil, AuthProperties authProperties, UserInfoProvider userInfoProvider) {
        this.jwtUtil = jwtUtil;
        this.authProperties = authProperties;
        this.userInfoProvider = userInfoProvider;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 获取 Authorization Header
        String authHeader = request.getHeader(authProperties.getTokenHeader());
        
        if (authHeader == null || authHeader.isEmpty()) {
            log.debug("请求未携带 {} Header: {}", authProperties.getTokenHeader(), request.getRequestURI());
            sendErrorResponse(response, 401, "请先登录");
            return false;
        }

        // 提取 Token
        String token = jwtUtil.extractTokenFromHeader(authHeader, authProperties.getTokenPrefix());
        
        if (token == null || token.isEmpty()) {
            log.debug("无法从 Header 中提取 Token");
            sendErrorResponse(response, 401, "请先登录");
            return false;
        }
        
        // 校验 Token
        if (!jwtUtil.validateToken(token)) {
            log.debug("Token 校验失败: {}...", maskToken(token));
            String message = authProperties.isDetailedErrorMessage() 
                    ? "Token 无效或已过期" 
                    : "认证失败";
            sendErrorResponse(response, 401, message);
            return false;
        }

        // 解析用户 ID
        Long userId;
        try {
            userId = jwtUtil.getUserIdFromToken(token);
        } catch (TokenException e) {
            log.warn("Token 解析失败: {}, 错误码: {}", e.getMessage(), e.getErrorCode());
            sendErrorResponse(response, 401, "Token 解析失败");
            return false;
        }

        // 将用户 ID 存入 ThreadLocal
        TokenHolder.setUserId(userId);

        // 如果启用了用户缓存，查询并缓存用户信息
        if (authProperties.isUserCacheEnabled() && userInfoProvider != null) {
            try {
                Object userInfo = userInfoProvider.getUserInfo(userId);
                if (userInfo != null) {
                    TokenHolder.setUser(userInfo);
                }
            } catch (Exception e) {
                log.error("查询用户信息失败: userId={}", userId, e);
            }
        }

        log.debug("用户认证成功: userId={}", userId);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 请求结束后清除 ThreadLocal，防止内存泄漏
        TokenHolder.clear();
    }

    /**
     * 发送错误响应
     */
    private void sendErrorResponse(HttpServletResponse response, int status, String message) throws Exception {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        String json = String.format(
                "{\"code\":%d,\"message\":\"%s\",\"data\":null}", 
                status, message
        );
        response.getWriter().write(json);
    }

    /**
     * 掩码 Token（仅显示前 10 个字符）
     */
    private String maskToken(String token) {
        if (token == null || token.length() <= AuthConstants.TOKEN_LOG_MASK_LENGTH) {
            return "***";
        }
        return token.substring(0, AuthConstants.TOKEN_LOG_MASK_LENGTH);
    }
}
