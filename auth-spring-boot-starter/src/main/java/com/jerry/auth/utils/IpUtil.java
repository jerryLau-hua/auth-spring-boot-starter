package com.jerry.auth.utils;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

/**
 * IP 地址工具类
 * 用于获取客户端真实 IP 地址，支持代理、负载均衡等场景
 * 
 * @author Common Auth
 * @date 2026-01-19
 */
@Slf4j
public class IpUtil {

    /**
     * 未知 IP 标识
     */
    private static final String UNKNOWN = "unknown";
    
    /**
     * 本地 IPv4 地址
     */
    private static final String LOCALHOST_IPV4 = "127.0.0.1";
    
    /**
     * 本地 IPv6 地址
     */
    private static final String LOCALHOST_IPV6 = "0:0:0:0:0:0:0:1";
    
    /**
     * IP 地址分隔符
     */
    private static final String IP_SEPARATOR = ",";
    
    /**
     * IP 地址最大长度
     */
    private static final int IP_MAX_LENGTH = 15;

    /**
     * 获取客户端真实 IP 地址
     * 
     * 支持以下场景：
     * 1. Nginx/Apache 等反向代理：X-Forwarded-For
     * 2. Squid 代理：X-Real-IP
     * 3. Cloudflare CDN：CF-Connecting-IP
     * 4. AWS ELB：X-Forwarded-For
     * 5. 直连：RemoteAddr
     * 
     * @param request HTTP 请求对象
     * @return 客户端 IP 地址
     */
    public static String getClientIp(HttpServletRequest request) {
        if (request == null) {
            log.warn("HttpServletRequest is null, cannot get client IP");
            return UNKNOWN;
        }

        String ip = null;

        // 1. 尝试从 X-Forwarded-For 获取（Nginx/Apache 反向代理）
        ip = request.getHeader("X-Forwarded-For");
        if (isValidIp(ip)) {
            // X-Forwarded-For 可能包含多个 IP，格式：client, proxy1, proxy2
            // 取第一个非 unknown 的 IP
            if (ip.contains(IP_SEPARATOR)) {
                ip = ip.split(IP_SEPARATOR)[0].trim();
            }
            log.debug("Get IP from X-Forwarded-For: {}", ip);
            return ip;
        }

        // 2. 尝试从 X-Real-IP 获取（Nginx 代理）
        ip = request.getHeader("X-Real-IP");
        if (isValidIp(ip)) {
            log.debug("Get IP from X-Real-IP: {}", ip);
            return ip;
        }

        // 3. 尝试从 CF-Connecting-IP 获取（Cloudflare CDN）
        ip = request.getHeader("CF-Connecting-IP");
        if (isValidIp(ip)) {
            log.debug("Get IP from CF-Connecting-IP: {}", ip);
            return ip;
        }

        // 4. 尝试从 Proxy-Client-IP 获取（Apache 代理）
        ip = request.getHeader("Proxy-Client-IP");
        if (isValidIp(ip)) {
            log.debug("Get IP from Proxy-Client-IP: {}", ip);
            return ip;
        }

        // 5. 尝试从 WL-Proxy-Client-IP 获取（WebLogic 代理）
        ip = request.getHeader("WL-Proxy-Client-IP");
        if (isValidIp(ip)) {
            log.debug("Get IP from WL-Proxy-Client-IP: {}", ip);
            return ip;
        }

        // 6. 尝试从 HTTP_CLIENT_IP 获取
        ip = request.getHeader("HTTP_CLIENT_IP");
        if (isValidIp(ip)) {
            log.debug("Get IP from HTTP_CLIENT_IP: {}", ip);
            return ip;
        }

        // 7. 尝试从 HTTP_X_FORWARDED_FOR 获取
        ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        if (isValidIp(ip)) {
            if (ip.contains(IP_SEPARATOR)) {
                ip = ip.split(IP_SEPARATOR)[0].trim();
            }
            log.debug("Get IP from HTTP_X_FORWARDED_FOR: {}", ip);
            return ip;
        }

        // 8. 直接从 RemoteAddr 获取（直连场景）
        ip = request.getRemoteAddr();
        if (isValidIp(ip)) {
            // 将 IPv6 本地地址转换为 IPv4
            if (LOCALHOST_IPV6.equals(ip)) {
                ip = LOCALHOST_IPV4;
            }
            log.debug("Get IP from RemoteAddr: {}", ip);
            return ip;
        }

        log.warn("Cannot get valid client IP, return unknown");
        return UNKNOWN;
    }

    /**
     * 验证 IP 地址是否有效
     * 
     * @param ip IP 地址
     * @return true: 有效，false: 无效
     */
    private static boolean isValidIp(String ip) {
        if (ip == null || ip.isEmpty() || UNKNOWN.equalsIgnoreCase(ip)) {
            return false;
        }
        
        // 去除前后空格
        ip = ip.trim();
        
        // 如果包含多个 IP，检查第一个
        if (ip.contains(IP_SEPARATOR)) {
            String firstIp = ip.split(IP_SEPARATOR)[0].trim();
            return isValidSingleIp(firstIp);
        }
        
        return isValidSingleIp(ip);
    }

    /**
     * 验证单个 IP 地址是否有效
     * 
     * @param ip IP 地址
     * @return true: 有效，false: 无效
     */
    private static boolean isValidSingleIp(String ip) {
        if (ip == null || ip.isEmpty() || UNKNOWN.equalsIgnoreCase(ip)) {
            return false;
        }
        
        // IPv6 本地地址也视为有效
        if (LOCALHOST_IPV6.equals(ip)) {
            return true;
        }
        
        // 简单的 IPv4 格式验证
        if (ip.length() <= IP_MAX_LENGTH) {
            String[] parts = ip.split("\\.");
            if (parts.length == 4) {
                try {
                    for (String part : parts) {
                        int num = Integer.parseInt(part);
                        if (num < 0 || num > 255) {
                            return false;
                        }
                    }
                    return true;
                } catch (NumberFormatException e) {
                    return false;
                }
            }
        }
        
        // IPv6 地址验证（简单判断，包含冒号）
        return ip.contains(":");
    }

    /**
     * 判断是否为内网 IP
     * 
     * 内网 IP 段：
     * - 10.0.0.0 ~ 10.255.255.255
     * - 172.16.0.0 ~ 172.31.255.255
     * - 192.168.0.0 ~ 192.168.255.255
     * - 127.0.0.0 ~ 127.255.255.255
     * 
     * @param ip IP 地址
     * @return true: 内网 IP，false: 外网 IP
     */
    public static boolean isInternalIp(String ip) {
        if (ip == null || ip.isEmpty() || UNKNOWN.equalsIgnoreCase(ip)) {
            return false;
        }

        // IPv6 本地地址
        if (LOCALHOST_IPV6.equals(ip)) {
            return true;
        }

        // 解析 IPv4 地址
        String[] parts = ip.split("\\.");
        if (parts.length != 4) {
            return false;
        }

        try {
            int part1 = Integer.parseInt(parts[0]);
            int part2 = Integer.parseInt(parts[1]);

            // 10.0.0.0 ~ 10.255.255.255
            if (part1 == 10) {
                return true;
            }

            // 172.16.0.0 ~ 172.31.255.255
            if (part1 == 172 && part2 >= 16 && part2 <= 31) {
                return true;
            }

            // 192.168.0.0 ~ 192.168.255.255
            if (part1 == 192 && part2 == 168) {
                return true;
            }

            // 127.0.0.0 ~ 127.255.255.255
            if (part1 == 127) {
                return true;
            }

            return false;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * 获取客户端 IP 类型
     * 
     * @param ip IP 地址
     * @return IP 类型：内网/外网/未知
     */
    public static String getIpType(String ip) {
        if (ip == null || ip.isEmpty() || UNKNOWN.equalsIgnoreCase(ip)) {
            return "未知";
        }
        
        return isInternalIp(ip) ? "内网" : "外网";
    }

    /**
     * 从请求中获取客户端 IP 并判断类型
     * 
     * @param request HTTP 请求对象
     * @return IP 信息（格式：IP地址 [类型]，如：192.168.1.1 [内网]）
     */
    public static String getClientIpWithType(HttpServletRequest request) {
        String ip = getClientIp(request);
        String type = getIpType(ip);
        return ip + " [" + type + "]";
    }
}
