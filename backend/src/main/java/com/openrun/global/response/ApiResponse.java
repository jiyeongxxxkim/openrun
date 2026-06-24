package com.openrun.global.response;

/** 공통 성공 응답 래퍼. 상세: docs/openrun_api.md §0 */
public record ApiResponse<T>(String resultCode, String msg, T data) {

    public static <T> ApiResponse<T> success(String msg, T data) {
        return new ApiResponse<>("SUCCESS", msg, data);
    }

    public static ApiResponse<Void> success(String msg) {
        return new ApiResponse<>("SUCCESS", msg, null);
    }
}
