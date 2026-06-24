package com.openrun.global.exception;

import com.openrun.global.error.ErrorCode;
import com.openrun.global.response.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(BusinessException e) {
        ErrorCode c = e.getErrorCode();
        // 4xx는 WARN, 5xx는 ERROR로 분리 로깅 (TraceId는 MDC에 자동 포함)
        if (c.getHttpStatus().is5xxServerError()) {
            log.error("[{}] {}", c.getCode(), c.getMessage(), e);
        } else {
            log.warn("[{}] {}", c.getCode(), c.getMessage());
        }
        return ResponseEntity.status(c.getHttpStatus()).body(ErrorResponse.of(c));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ErrorResponse.of(ErrorCode.INVALID_INPUT_VALUE));
    }

    // 호출↔취소 race(INV-6) 등 낙관적 락 충돌 → 잘못된 상태 처리로 응답
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ErrorResponse> handleOptimisticLock(ObjectOptimisticLockingFailureException e) {
        log.warn("[OPTIMISTIC_LOCK] {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ErrorResponse.of(ErrorCode.INVALID_TICKET_STATUS));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception e) {
        log.error("[INTERNAL_SERVER_ERROR] {}", e.getMessage(), e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of(ErrorCode.INTERNAL_SERVER_ERROR));
    }
}
