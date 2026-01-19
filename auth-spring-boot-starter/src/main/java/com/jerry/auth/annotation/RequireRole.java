package com.jerry.auth.annotation;

import java.lang.annotation.*;

/**
 * 需要指定角色才能访问
 * 可以标注在方法或类上
 * 
 * 使用示例：
 * @RequireRole("admin")
 * @RequireRole(value = {"admin", "manager"}, logical = Logical.OR)
 * 
 * @author Common Auth
 * @date 2026-01-15
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireRole {
    
    /**
     * 需要的角色列表
     */
    String[] value();
    
    /**
     * 逻辑关系：AND（需要所有角色）或 OR（需要任意一个角色）
     * 默认 AND
     */
    Logical logical() default Logical.AND;
    
    enum Logical {
        AND, OR
    }
}
