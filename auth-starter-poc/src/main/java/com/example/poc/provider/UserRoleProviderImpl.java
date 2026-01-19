package com.example.poc.provider;

import com.jerry.auth.provider.UserRoleProvider;
import com.example.poc.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 用户角色权限提供者实现
 * 
 * @author POC
 * @date 2026-01-15
 */
@Component
@Slf4j
public class UserRoleProviderImpl implements UserRoleProvider {
    
    @Autowired
    private UserService userService;
    
    @Override
    public List<String> getUserRoles(Long userId) {
        log.debug("查询用户角色: userId={}", userId);
        return userService.getUserRoles(userId);
    }
    
    @Override
    public List<String> getUserPermissions(Long userId) {
        log.debug("查询用户权限: userId={}", userId);
        return userService.getUserPermissions(userId);
    }
}
