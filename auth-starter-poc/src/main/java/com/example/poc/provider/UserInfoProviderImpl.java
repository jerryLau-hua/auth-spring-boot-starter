package com.example.poc.provider;

import com.jerry.auth.provider.UserInfoProvider;
import com.example.poc.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 用户信息提供者实现
 * 
 * @author POC
 * @date 2026-01-15
 */
@Component
@Slf4j
public class UserInfoProviderImpl implements UserInfoProvider {
    
    @Autowired
    private UserService userService;
    
    @Override
    public Object getUserInfo(Long userId) {
        log.debug("查询用户信息: userId={}", userId);
        return userService.getUserById(userId);
    }
}
