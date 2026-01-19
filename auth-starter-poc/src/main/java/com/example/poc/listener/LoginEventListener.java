package com.example.poc.listener;

import com.jerry.auth.event.LoginEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 登录事件监听器
 * 
 * @author POC
 * @date 2026-01-15
 */
@Component
@Slf4j
public class LoginEventListener {
    
    @EventListener
    public void handleLoginEvent(LoginEvent event) {
        if (event.isSuccess()) {
            log.info("======================== 登录成功 ========================");
            log.info("用户ID: {}", event.getUserId());
            log.info("IP地址: {}", event.getIp());
            log.info("User-Agent: {}", event.getUserAgent());
            log.info("登录时间: {}", event.getLoginTime());
            log.info("========================================================");
        } else {
            log.warn("======================== 登录失败 ========================");
            log.warn("IP地址: {}", event.getIp());
            log.warn("User-Agent: {}", event.getUserAgent());
            log.warn("失败原因: {}", event.getMessage());
            log.warn("========================================================");
        }
    }
}
