package com.jerry.auth.provider;

/**
 * 用户信息提供者接口
 * 业务系统可以实现此接口，提供用户信息查询能力
 * 拦截器会使用此接口查询用户信息并缓存到 ThreadLocal
 * 
 * @author Common Auth
 * @date 2026-01-15
 */
public interface UserInfoProvider {
    
    /**
     * 根据用户 ID 获取用户信息
     * 
     * @param userId 用户 ID
     * @return 用户信息对象（可以是任意类型）
     */
    Object getUserInfo(Long userId);
}
