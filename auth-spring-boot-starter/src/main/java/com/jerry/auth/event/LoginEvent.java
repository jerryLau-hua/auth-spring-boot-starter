package com.jerry.auth.event;

import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 登录事件
 * 当用户登录成功时发布此事件
 * 
 * @author Common Auth
 * @date 2026-01-15
 */
@Getter
public class LoginEvent {
    
    private final Long userId;
    private final String ip;
    private final String userAgent;
    private final LocalDateTime loginTime;
    private final boolean success;
    private final String message;
    
    public LoginEvent(Long userId, String ip, String userAgent, boolean success, String message) {
        this.userId = userId;
        this.ip = ip;
        this.userAgent = userAgent;
        this.loginTime = LocalDateTime.now();
        this.success = success;
        this.message = message;
    }
    
    public static LoginEvent success(Long userId, String ip, String userAgent) {
        return new LoginEvent(userId, ip, userAgent, true, "登录成功");
    }
    
    public static LoginEvent failure(String ip, String userAgent, String message) {
        return new LoginEvent(null, ip, userAgent, false, message);
    }
}
