package com.demo2.common;

/**
 * 모든 REST API가 돌려주는 공통 응답 모양.
 * 예) { "success": true, "data": {...}, "message": "저장되었습니다." }
 */
public record ApiResponse<T>(boolean success, T data, String message) {

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, null);
    }

    public static <T> ApiResponse<T> ok(T data, String message) {
        return new ApiResponse<>(true, data, message);
    }

    public static ApiResponse<Void> fail(String message) {
        return new ApiResponse<>(false, null, message);
    }
}