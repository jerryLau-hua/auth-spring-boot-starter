package com.example.poc.service;

import com.example.poc.model.User;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 用户服务（模拟）
 * 
 * @author POC
 * @date 2026-01-15
 */
@Service
public class UserService {
    
    // 模拟数据库
    private final Map<Long, User> users = new ConcurrentHashMap<>();
    private final Map<String, User> usernameIndex = new ConcurrentHashMap<>();
    
    public UserService() {
        // 初始化测试数据
        createUser(new User(1L, "admin", "admin123", "管理员", "admin"));
        createUser(new User(2L, "user", "user123", "普通用户", "user"));
        createUser(new User(3L, "guest", "guest123", "访客", "guest"));
    }
    
    private void createUser(User user) {
        users.put(user.getId(), user);
        usernameIndex.put(user.getUsername(), user);
    }
    
    /**
     * 根据用户名和密码登录
     */
    public User login(String username, String password) {
        User user = usernameIndex.get(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }
    
    /**
     * 根据 ID 获取用户
     */
    public User getUserById(Long userId) {
        return users.get(userId);
    }
    
    /**
     * 获取用户角色
     */
    public List<String> getUserRoles(Long userId) {
        User user = users.get(userId);
        if (user == null) {
            return new ArrayList<>();
        }
        
        List<String> roles = new ArrayList<>();
        roles.add(user.getRole());
        return roles;
    }
    
    /**
     * 获取用户权限
     */
    public List<String> getUserPermissions(Long userId) {
        User user = users.get(userId);
        if (user == null) {
            return new ArrayList<>();
        }
        
        List<String> permissions = new ArrayList<>();
        
        // 根据角色分配权限
        switch (user.getRole()) {
            case "admin":
                permissions.add("user:view");
                permissions.add("user:edit");
                permissions.add("user:delete");
                permissions.add("system:manage");
                break;
            case "user":
                permissions.add("user:view");
                permissions.add("user:edit");
                break;
            case "guest":
                permissions.add("user:view");
                break;
        }
        
        return permissions;
    }
}
