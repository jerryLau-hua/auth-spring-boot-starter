package com.example.poc.controller;


import com.example.poc.model.BaseResponse;
import com.jerry.auth.annotation.RequireRole;
import com.jerry.auth.utils.TokenHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员控制器
 * 
 * @author POC
 * @date 2026-01-15
 */
@RestController
@RequestMapping("/api/admin")
@RequireRole("admin")  // 整个 Controller 需要 admin 角色
@Slf4j
public class AdminController {
    
    /**
     * 管理员仪表盘（继承类级别的 admin 角色要求）
     */
    @GetMapping("/dashboard")
    public BaseResponse<String> getDashboard() {
        Long userId = TokenHolder.getUserId();
        log.info("访问管理员仪表盘: userId={}", userId);
        
        return BaseResponse.success("管理员仪表盘数据");
    }
    
    /**
     * 系统管理（需要 admin 或 super-admin 角色，满足任意一个即可）
     */
    @RequireRole(value = {"admin", "super-admin"}, logical = RequireRole.Logical.OR)
    @GetMapping("/system")
    public BaseResponse<String> manageSystem() {
        Long userId = TokenHolder.getUserId();
        log.info("系统管理: userId={}", userId);
        
        return BaseResponse.success("系统管理页面");
    }
}
