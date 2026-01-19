package com.jerry.auth.provider;

import java.util.List;

/**
 * 用户角色和权限提供者接口
 * 业务系统需要实现此接口，提供用户的角色和权限信息
 * 
 * @author Common Auth
 * @date 2026-01-15
 */
public interface UserRoleProvider {
    
    /**
     * 获取用户的角色列表
     * 
     * @param userId 用户 ID
     * @return 角色列表（如 ["admin", "user"]）
     */
    List<String> getUserRoles(Long userId);
    
    /**
     * 获取用户的权限列表
     * 
     * @param userId 用户 ID
     * @return 权限列表（如 ["user:view", "user:edit"]）
     */
    List<String> getUserPermissions(Long userId);
    
    /**
     * 检查用户是否拥有指定角色
     * 默认实现，子类可以覆盖以优化性能
     * 
     * @param userId 用户 ID
     * @param role 角色
     * @return true: 拥有，false: 没有
     */
    default boolean hasRole(Long userId, String role) {
        List<String> roles = getUserRoles(userId);
        return roles != null && roles.contains(role);
    }
    
    /**
     * 检查用户是否拥有指定权限
     * 默认实现，子类可以覆盖以优化性能
     * 
     * @param userId 用户 ID
     * @param permission 权限
     * @return true: 拥有，false: 没有
     */
    default boolean hasPermission(Long userId, String permission) {
        List<String> permissions = getUserPermissions(userId);
        return permissions != null && permissions.contains(permission);
    }
}
