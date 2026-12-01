package com.walletguardian.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ApiResponse<T> {
    private final boolean success;
    private final T data;
    private final String message;
    private final String errorCode;

    // 성공 응답
    public static <T> ApiResponse<T> success(T data){
        return new ApiResponse<>(true,data, null, null);
    }

    // 실패 응답
    public static <T> ApiResponse<T> fail(String message, String errorCode){
        return new ApiResponse<>(false, null, message, errorCode);
    }
}
