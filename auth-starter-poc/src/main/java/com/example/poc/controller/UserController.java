package com.example.poc.controller;

import com.example.poc.model.BaseResponse;
import com.example.poc.model.User;
import com.jerry.auth.annotation.RequirePermission;
import com.jerry.auth.utils.TokenHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 * 
 * @author POC
 * @date 2026-01-15
 */
@RestController
@RequestMapping("/api/users")
@Slf4j
public class UserController {
    
    /**
     * 获取当前用户信息（需要登录）
     */
    @GetMapping("/me")
    public BaseResponse<User> getCurrentUser() {
        Long userId = TokenHolder.getUserId();
        User user = TokenHolder.getUser();
        
        log.info("获取当前用户信息: userId={}, username={}", userId, user.getUsername());
        
        return BaseResponse.success(user);
    }
    
    /**
     * 查看用户列表（需要 user:view 权限）
     */
    @RequirePermission("user:view")
    @GetMapping("/list")
    public BaseResponse<String> listUsers() {
        Long userId = TokenHolder.getUserId();
        log.info("查看用户列表: userId={}", userId);
        
        return BaseResponse.success("用户列表：[admin, user, guest]");
    }
    
    /**
     * 编辑用户（需要 user:edit 权限）
     */
    @RequirePermission("user:edit")
    @PutMapping("/{id}")
    public BaseResponse<String> updateUser(@PathVariable Long id) {
        Long userId = TokenHolder.getUserId();
        log.info("编辑用户: userId={}, targetId={}", userId, id);
        
        return BaseResponse.success("用户编辑成功");
    }
    
    /**
     * 删除用户（需要 user:delete 权限）
     */
    @RequirePermission("user:delete")
    @DeleteMapping("/{id}")
    public BaseResponse<String> deleteUser(@PathVariable Long id) {
        Long userId = TokenHolder.getUserId();
        log.info("删除用户: userId={}, targetId={}", userId, id);
        
        return BaseResponse.success("用户删除成功");
    }
}
