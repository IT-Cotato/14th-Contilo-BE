package com.contilo.global.response;

public record ApiResponse<T>(T data) {

    public static <T> ApiResponse<T> of(T data) {
        return new ApiResponse<>(data);
    }

    public static ApiResponse<Void> success() {    // 반환할 데이터가 없을 때
        return new ApiResponse<>(null);
    }
}