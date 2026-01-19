package com.example.poc.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 通用响应类
 * 
 * @author POC
 * @date 2026-01-15
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BaseResponse<T> {
    
    private Integer code;
    private String message;
    private T data;
    
    public static <T> BaseResponse<T> success(T data) {
        return new BaseResponse<>(200, "成功", data);
    }
    
    public static <T> BaseResponse<T> error(Integer code, String message) {
        return new BaseResponse<>(code, message, null);
    }
}
