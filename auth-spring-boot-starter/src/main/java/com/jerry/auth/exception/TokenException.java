package com.jerry.auth.exception;

/**
 * Token 相关异常
 * 
 * @author Common Auth
 * @date 2026-01-15
 */
public class TokenException extends RuntimeException {
    
    private final TokenErrorCode errorCode;
    
    public TokenException(String message) {
        super(message);
        this.errorCode = TokenErrorCode.UNKNOWN;
    }
    
    public TokenException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = TokenErrorCode.UNKNOWN;
    }
    
    public TokenException(TokenErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
    
    public TokenException(TokenErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
    
    public TokenErrorCode getErrorCode() {
        return errorCode;
    }
    
    /**
     * Token 错误码
     */
    public enum TokenErrorCode {
        EXPIRED("Token 已过期"),
        INVALID_SIGNATURE("Token 签名无效"),
        MALFORMED("Token 格式错误"),
        MISSING_CLAIM("Token 缺少必要声明"),
        PARSE_ERROR("Token 解析失败"),
        UNKNOWN("未知错误");
        
        private final String description;
        
        TokenErrorCode(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}
