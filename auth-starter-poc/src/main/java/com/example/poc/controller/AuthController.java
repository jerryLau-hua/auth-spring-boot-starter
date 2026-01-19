package com.example.poc.controller;

import com.jerry.auth.event.LoginEventPublisher;
import com.jerry.auth.utils.IpUtil;
import com.jerry.auth.utils.JwtUtil;
import com.example.poc.model.BaseResponse;
import com.example.poc.model.User;
import com.example.poc.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 * 
 * @author POC
 * @date 2026-01-15
 */
@RestController
@RequestMapping("/api/auth")
@Slf4j
public class AuthController {
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private LoginEventPublisher loginEventPublisher;
    
    /**
     * 登录
     */
    @PostMapping("/login")
    public BaseResponse<LoginResult> login(@RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        // 使用 starter 提供的 IpUtil 获取真实 IP（支持代理/CDN）
        String ip = IpUtil.getClientIp(httpRequest);
        String ipWithType = IpUtil.getClientIpWithType(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");
        
        log.info("登录请求: username={}, ip={}", request.getUsername(), ipWithType);
        
        // 验证用户名密码
        User user = userService.login(request.getUsername(), request.getPassword());
        
        if (user == null) {
            log.warn("登录失败: 用户名或密码错误");
            
            // 发布登录失败事件
            loginEventPublisher.publishLoginFailure(ip, userAgent, "用户名或密码错误");
            
            return BaseResponse.error(401, "用户名或密码错误");
        }
        
        // 生成 JWT Token
        String token = jwtUtil.generateToken(user.getId());
        
        log.info("登录成功: userId={}, username={}", user.getId(), user.getUsername());
        
        // 发布登录成功事件
        loginEventPublisher.publishLoginSuccess(user.getId(), ip, userAgent);
        
        return BaseResponse.success(new LoginResult(token, user));
    }
    
    /**
     * 刷新 Token
     */
    @PostMapping("/refresh-token")
    public BaseResponse<String> refreshToken(@RequestHeader("Authorization") String authHeader) {
        String oldToken = jwtUtil.extractTokenFromHeader(authHeader, "Bearer ");
        String newToken = jwtUtil.refreshToken(oldToken);
        
        if (newToken == null) {
            return BaseResponse.error(401, "Token 刷新失败");
        }
        
        return BaseResponse.success(newToken);
    }
    

    
    /**
     * 登录请求
     */
    @Data
    public static class LoginRequest {
        private String username;
        private String password;
    }
    
    /**
     * 登录结果
     */
    @Data
    public static class LoginResult {
        private String token;
        private Long userId;
        private String username;
        private String nickname;
        private String role;
        
        public LoginResult(String token, User user) {
            this.token = token;
            this.userId = user.getId();
            this.username = user.getUsername();
            this.nickname = user.getNickname();
            this.role = user.getRole();
            // 不返回密码，也不修改原对象
        }
    }
}
