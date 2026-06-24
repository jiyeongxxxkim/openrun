package com.openrun.global.response;

import com.openrun.global.error.ErrorCode;

import java.time.LocalDateTime;

/** 공통 에러 응답. 상세: docs/openrun_errorcodes.md §1 */
public record ErrorResponse(int status, String code, String message, LocalDateTime timestamp) {

    public static ErrorResponse of(ErrorCode e) {
        return new ErrorResponse(e.getHttpStatus().value(), e.getCode(), e.getMessage(), LocalDateTime.now());
    }
}
