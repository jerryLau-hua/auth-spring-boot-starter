package com.jerry.auth.event;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * 登录事件发布器
 * 用于发布登录相关的事件
 * 
 * @author Common Auth
 * @date 2026-01-15
 */
@Component
@Slf4j
public class LoginEventPublisher {
    
    private final ApplicationEventPublisher eventPublisher;
    
    public LoginEventPublisher(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }
    
    /**
     * 发布登录成功事件
     */
    public void publishLoginSuccess(Long userId, String ip, String userAgent) {
        LoginEvent event = LoginEvent.success(userId, ip, userAgent);
        eventPublisher.publishEvent(event);
        log.debug("发布登录成功事件: userId={}, ip={}", userId, ip);
    }
    
    /**
     * 发布登录失败事件
     */
    public void publishLoginFailure(String ip, String userAgent, String message) {
        LoginEvent event = LoginEvent.failure(ip, userAgent, message);
        eventPublisher.publishEvent(event);
        log.debug("发布登录失败事件: ip={}, message={}", ip, message);
    }
}
