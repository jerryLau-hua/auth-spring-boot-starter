package com.example.poc.model;

import lombok.Data;

/**
 * 用户实体
 * 
 * @author POC
 * @date 2026-01-15
 */
@Data
public class User {
    
    private Long id;
    private String username;
    private String password;
    private String nickname;
    private String role;  // admin, user, guest
    
    public User() {
    }
    
    public User(Long id, String username, String password, String nickname, String role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.nickname = nickname;
        this.role = role;
    }
}
