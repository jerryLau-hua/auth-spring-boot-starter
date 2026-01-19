package com.jerry.auth.utils;

import com.jerry.auth.exception.TokenException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import lombok.extern.slf4j.Slf4j;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具类
 * 负责生成、解析和校验 JWT Token
 * 
 * @author Common Auth
 * @date 2026-01-15
 */
@Slf4j
public class JwtUtil {

    private final String secretKey;
    private final long expirationTime;

    public JwtUtil(String secretKey, long expirationTime) {
        if (secretKey == null || secretKey.trim().isEmpty()) {
            throw new IllegalArgumentException("JWT 密钥不能为空");
        }
        if (expirationTime <= 0) {
            throw new IllegalArgumentException("JWT 过期时间必须大于 0");
        }
        this.secretKey = secretKey;
        this.expirationTime = expirationTime;
    }

    /**
     * 生成签名密钥
     */
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes());
    }

    /**
     * 生成 JWT Token
     *
     * @param userId 用户 ID
     * @return JWT Token 字符串
     * @throws IllegalArgumentException 如果 userId 无效
     */
    public String generateToken(Long userId) {
        return generateToken(userId, null);
    }

    /**
     * 生成 JWT Token
     *
     * @param userId 用户 ID
     * @param extraClaims 额外的声明信息
     * @return JWT Token 字符串
     * @throws IllegalArgumentException 如果参数无效
     */
    public String generateToken(Long userId, Map<String, Object> extraClaims) {
        // 输入验证
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("userId 不能为空或小于等于 0");
        }
        
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        
        if (extraClaims != null && !extraClaims.isEmpty()) {
            claims.putAll(extraClaims);
        }

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expirationTime);

        String token = Jwts.builder()
                .setClaims(claims)
                .setSubject(String.valueOf(userId))
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();

        log.debug("生成 JWT Token，userId: {}, 过期时间: {}", userId, expiryDate);
        return token;
    }

    /**
     * 从 Token 中解析用户 ID
     *
     * @param token JWT Token
     * @return 用户 ID
     * @throws TokenException 如果 Token 无效或解析失败
     */
    public Long getUserIdFromToken(String token) {
        validateTokenNotEmpty(token);
        
        try {
            Claims claims = parseToken(token);
            Object userIdObj = claims.get("userId");
            
            if (userIdObj == null) {
                throw new TokenException(
                    TokenException.TokenErrorCode.MISSING_CLAIM,
                    "Token 中缺少 userId 声明"
                );
            }
            
            // 处理不同类型的 userId
            if (userIdObj instanceof Integer) {
                return ((Integer) userIdObj).longValue();
            } else if (userIdObj instanceof Long) {
                return (Long) userIdObj;
            }
            
            try {
                return Long.valueOf(userIdObj.toString());
            } catch (NumberFormatException e) {
                throw new TokenException(
                    TokenException.TokenErrorCode.PARSE_ERROR,
                    "Token 中的 userId 格式无效: " + userIdObj,
                    e
                );
            }
        } catch (ExpiredJwtException e) {
            throw new TokenException(TokenException.TokenErrorCode.EXPIRED, "Token 已过期", e);
        } catch (MalformedJwtException e) {
            throw new TokenException(TokenException.TokenErrorCode.MALFORMED, "Token 格式错误", e);
        } catch (SignatureException e) {
            throw new TokenException(TokenException.TokenErrorCode.INVALID_SIGNATURE, "Token 签名无效", e);
        } catch (TokenException e) {
            throw e;  // 重新抛出 TokenException
        } catch (Exception e) {
            throw new TokenException(TokenException.TokenErrorCode.PARSE_ERROR, "Token 解析失败: " + e.getMessage(), e);
        }
    }

    /**
     * 从 Token 中获取指定的声明
     *
     * @param token JWT Token
     * @param claimName 声明名称
     * @return 声明值
     * @throws TokenException 如果 Token 无效
     */
    public Object getClaimFromToken(String token, String claimName) {
        validateTokenNotEmpty(token);
        
        if (claimName == null || claimName.trim().isEmpty()) {
            throw new IllegalArgumentException("claimName 不能为空");
        }
        
        try {
            Claims claims = parseToken(token);
            return claims.get(claimName);
        } catch (ExpiredJwtException e) {
            throw new TokenException(TokenException.TokenErrorCode.EXPIRED, "Token 已过期", e);
        } catch (MalformedJwtException e) {
            throw new TokenException(TokenException.TokenErrorCode.MALFORMED, "Token 格式错误", e);
        } catch (SignatureException e) {
            throw new TokenException(TokenException.TokenErrorCode.INVALID_SIGNATURE, "Token 签名无效", e);
        } catch (Exception e) {
            throw new TokenException(TokenException.TokenErrorCode.PARSE_ERROR, "解析 Token 声明失败", e);
        }
    }

    /**
     * 解析 Token
     *
     * @param token JWT Token
     * @return Claims
     */
    private Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 校验 Token 是否有效
     *
     * @param token JWT Token
     * @return true: 有效, false: 无效
     */
    public boolean validateToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            log.debug("Token 为空");
            return false;
        }
        
        try {
            Claims claims = parseToken(token);
            Date expiration = claims.getExpiration();
            boolean isValid = expiration.after(new Date());
            
            if (!isValid) {
                log.debug("Token 已过期");
            }
            
            return isValid;
        } catch (ExpiredJwtException e) {
            log.debug("Token 已过期");
            return false;
        } catch (MalformedJwtException e) {
            log.warn("Token 格式错误: {}", maskToken(token));
            return false;
        } catch (SignatureException e) {
            log.error("Token 签名验证失败，可能存在安全风险: {}", maskToken(token));
            return false;
        } catch (Exception e) {
            log.error("Token 校验异常: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 刷新 Token
     *
     * @param token 旧 Token
     * @return 新 Token
     * @throws TokenException 如果刷新失败
     */
    public String refreshToken(String token) {
        validateTokenNotEmpty(token);
        
        try {
            Claims claims = parseToken(token);
            Long userId = getUserIdFromToken(token);
            
            // 移除时间相关的声明
            claims.remove("iat");
            claims.remove("exp");
            claims.remove("sub");
            
            return generateToken(userId, claims);
        } catch (TokenException e) {
            throw e;
        } catch (Exception e) {
            throw new TokenException(TokenException.TokenErrorCode.PARSE_ERROR, "刷新 Token 失败", e);
        }
    }

    /**
     * 从 Authorization Header 中提取 Token
     * 支持 "Bearer <token>" 格式
     *
     * @param authHeader Authorization Header
     * @param prefix Token 前缀（如 "Bearer "）
     * @return Token 字符串
     */
    public String extractTokenFromHeader(String authHeader, String prefix) {
        if (authHeader == null || authHeader.trim().isEmpty()) {
            return null;
        }
        
        if (prefix != null && authHeader.startsWith(prefix)) {
            return authHeader.substring(prefix.length()).trim();
        }
        
        return authHeader.trim();
    }

    /**
     * 验证 Token 不为空
     */
    private void validateTokenNotEmpty(String token) {
        if (token == null || token.trim().isEmpty()) {
            throw new IllegalArgumentException("Token 不能为空");
        }
    }

    /**
     * 掩码 Token（仅显示前 10 个字符，用于日志）
     */
    private String maskToken(String token) {
        if (token == null || token.length() <= 10) {
            return "***";
        }
        return token.substring(0, 10) + "...";
    }
}
