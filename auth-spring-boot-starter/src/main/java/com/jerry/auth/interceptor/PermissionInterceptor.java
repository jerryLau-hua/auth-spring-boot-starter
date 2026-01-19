package com.jerry.auth.interceptor;

import com.jerry.auth.annotation.RequirePermission;
import com.jerry.auth.annotation.RequireRole;
import com.jerry.auth.provider.UserRoleProvider;
import com.jerry.auth.utils.TokenHolder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * 权限拦截器
 * 检查方法上的 @RequireRole 和 @RequirePermission 注解
 * 
 * @author Common Auth
 * @date 2026-01-15
 */
@Slf4j
public class PermissionInterceptor implements HandlerInterceptor {

    private final UserRoleProvider userRoleProvider;

    public PermissionInterceptor(UserRoleProvider userRoleProvider) {
        this.userRoleProvider = userRoleProvider;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        Method method = handlerMethod.getMethod();

        // 获取当前用户 ID
        Long userId = TokenHolder.getUserId();
        if (userId == null) {
            log.warn("权限检查失败：用户未登录");
            sendErrorResponse(response, 401, "请先登录");
            return false;
        }

        // 检查方法上的注解
        RequireRole requireRole = method.getAnnotation(RequireRole.class);
        RequirePermission requirePermission = method.getAnnotation(RequirePermission.class);

        // 如果方法上没有注解，检查类上的注解
        if (requireRole == null) {
            requireRole = method.getDeclaringClass().getAnnotation(RequireRole.class);
        }
        if (requirePermission == null) {
            requirePermission = method.getDeclaringClass().getAnnotation(RequirePermission.class);
        }

        // 检查角色
        if (requireRole != null) {
            if (!checkRoles(userId, requireRole)) {
                log.warn("用户 {} 角色权限不足，需要: {}", userId, Arrays.toString(requireRole.value()));
                sendErrorResponse(response, 403, "权限不足");
                return false;
            }
        }

        // 检查权限
        if (requirePermission != null) {
            if (!checkPermissions(userId, requirePermission)) {
                log.warn("用户 {} 操作权限不足，需要: {}", userId, Arrays.toString(requirePermission.value()));
                sendErrorResponse(response, 403, "权限不足");
                return false;
            }
        }

        return true;
    }

    /**
     * 检查角色
     */
    private boolean checkRoles(Long userId, RequireRole requireRole) {
        String[] roles = requireRole.value();
        RequireRole.Logical logical = requireRole.logical();

        if (logical == RequireRole.Logical.AND) {
            // 需要所有角色
            for (String role : roles) {
                if (!userRoleProvider.hasRole(userId, role)) {
                    return false;
                }
            }
            return true;
        } else {
            // 需要任意一个角色
            for (String role : roles) {
                if (userRoleProvider.hasRole(userId, role)) {
                    return true;
                }
            }
            return false;
        }
    }

    /**
     * 检查权限
     */
    private boolean checkPermissions(Long userId, RequirePermission requirePermission) {
        String[] permissions = requirePermission.value();
        RequirePermission.Logical logical = requirePermission.logical();

        if (logical == RequirePermission.Logical.AND) {
            // 需要所有权限
            for (String permission : permissions) {
                if (!userRoleProvider.hasPermission(userId, permission)) {
                    return false;
                }
            }
            return true;
        } else {
            // 需要任意一个权限
            for (String permission : permissions) {
                if (userRoleProvider.hasPermission(userId, permission)) {
                    return true;
                }
            }
            return false;
        }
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
}
