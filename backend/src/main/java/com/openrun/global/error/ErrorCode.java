package com.openrun.global.error;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * 전역 에러코드. 3자 접두사 체계 — 상세: docs/openrun_errorcodes.md
 * COM(공통) / MBR(회원) / STR(매장) / WAIT(웨이팅) / RSV(예약) / ADM(관리자)
 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // ===== [COM] 공통 =====
    INVALID_INPUT_VALUE(HttpStatus.BAD_REQUEST, "COM001", "잘못된 입력값입니다."),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "COM002", "인증이 필요합니다."),
    FORBIDDEN(HttpStatus.FORBIDDEN, "COM003", "접근 권한이 없습니다."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "COM004", "서버 내부 오류가 발생했습니다."),
    TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "COM005", "토큰이 만료되었습니다."),
    TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "COM006", "유효하지 않은 토큰입니다."),
    TOO_MANY_REQUESTS(HttpStatus.TOO_MANY_REQUESTS, "COM007", "요청이 너무 많습니다. 잠시 후 다시 시도해주세요."),
    SERVICE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "COM008", "일시적으로 서비스를 이용할 수 없습니다."),
    DUPLICATE_REQUEST(HttpStatus.CONFLICT, "COM009", "이미 처리 중인 요청입니다."),

    // ===== [MBR] 회원 =====
    MEMBER_NOT_FOUND(HttpStatus.NOT_FOUND, "MBR001", "존재하지 않는 회원입니다."),
    DUPLICATE_EMAIL(HttpStatus.CONFLICT, "MBR002", "이미 가입된 이메일입니다."),
    DUPLICATE_NICKNAME(HttpStatus.CONFLICT, "MBR003", "이미 사용 중인 닉네임입니다."),
    MEMBER_SUSPENDED(HttpStatus.FORBIDDEN, "MBR004", "이용이 제한된 회원입니다."),
    INVALID_PASSWORD(HttpStatus.UNAUTHORIZED, "MBR005", "비밀번호가 일치하지 않습니다."),

    // ===== [STR] 매장 =====
    STORE_NOT_FOUND(HttpStatus.NOT_FOUND, "STR001", "존재하지 않는 매장입니다."),
    STORE_NOT_APPROVED(HttpStatus.BAD_REQUEST, "STR002", "승인되지 않은 매장입니다."),
    STORE_ACCESS_DENIED(HttpStatus.FORBIDDEN, "STR003", "해당 매장에 대한 권한이 없습니다."),
    STORE_SUSPENDED(HttpStatus.BAD_REQUEST, "STR004", "정지된 매장입니다."),

    // ===== [WAIT] 웨이팅 =====
    SESSION_NOT_FOUND(HttpStatus.NOT_FOUND, "WAIT001", "존재하지 않는 웨이팅 세션입니다."),
    SESSION_NOT_OPEN(HttpStatus.BAD_REQUEST, "WAIT002", "현재 웨이팅 등록이 가능한 상태가 아닙니다."),
    DUPLICATE_WAITING(HttpStatus.CONFLICT, "WAIT003", "이미 해당 웨이팅에 등록되어 있습니다."),
    TICKET_NOT_FOUND(HttpStatus.NOT_FOUND, "WAIT004", "웨이팅 내역을 찾을 수 없습니다."),
    TICKET_ACCESS_DENIED(HttpStatus.FORBIDDEN, "WAIT005", "본인의 웨이팅만 처리할 수 있습니다."),
    INVALID_TICKET_STATUS(HttpStatus.BAD_REQUEST, "WAIT006", "현재 상태에서는 처리할 수 없는 요청입니다."),
    TICKET_ALREADY_CANCELED(HttpStatus.CONFLICT, "WAIT007", "이미 취소된 웨이팅입니다."),
    SESSION_INVALID_STATUS(HttpStatus.BAD_REQUEST, "WAIT008", "세션 상태를 변경할 수 없습니다."),

    // ===== [RSV] 예약 =====
    SLOT_NOT_FOUND(HttpStatus.NOT_FOUND, "RSV001", "존재하지 않는 예약 슬롯입니다."),
    SLOT_NOT_OPEN(HttpStatus.BAD_REQUEST, "RSV002", "현재 예약이 가능한 상태가 아닙니다."),
    SLOT_CAPACITY_EXCEEDED(HttpStatus.CONFLICT, "RSV003", "예약 정원이 마감되었습니다."),
    DUPLICATE_RESERVATION(HttpStatus.CONFLICT, "RSV004", "이미 해당 슬롯에 예약되어 있습니다."),
    RESERVATION_NOT_FOUND(HttpStatus.NOT_FOUND, "RSV005", "예약 내역을 찾을 수 없습니다."),
    RESERVATION_ACCESS_DENIED(HttpStatus.FORBIDDEN, "RSV006", "본인의 예약만 처리할 수 있습니다."),
    INVALID_RESERVATION_STATUS(HttpStatus.BAD_REQUEST, "RSV007", "현재 상태에서는 처리할 수 없는 예약입니다."),

    // ===== [ADM] 관리자 =====
    ADMIN_PERMISSION_REQUIRED(HttpStatus.FORBIDDEN, "ADM001", "관리자 권한이 필요합니다."),
    INVALID_STORE_STATUS_CHANGE(HttpStatus.BAD_REQUEST, "ADM002", "올바르지 않은 매장 상태 변경 요청입니다."),
    ALREADY_PROCESSED(HttpStatus.BAD_REQUEST, "ADM003", "이미 처리된 요청입니다.");

    private final HttpStatus httpStatus;
    private final String code;
    private final String message;
}
