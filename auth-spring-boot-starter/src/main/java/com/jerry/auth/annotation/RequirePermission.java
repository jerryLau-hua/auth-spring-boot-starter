package com.jerry.auth.annotation;

import java.lang.annotation.*;

/**
 * 需要指定权限才能访问
 * 可以标注在方法或类上
 * 
 * 使用示例：
 * @RequirePermission("user:edit")
 * @RequirePermission(value = {"user:view", "user:edit"}, logical = Logical.OR)
 * 
 * @author Common Auth
 * @date 2026-01-15
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequirePermission {
    
    /**
     * 需要的权限列表
     */
    String[] value();
    
    /**
     * 逻辑关系：AND（需要所有权限）或 OR（需要任意一个权限）
     * 默认 AND
     */
    Logical logical() default Logical.AND;
    
    enum Logical {
        AND, OR
    }
}
