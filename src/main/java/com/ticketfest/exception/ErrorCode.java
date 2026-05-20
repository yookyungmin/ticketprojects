package com.ticketfest.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "AUTH_001", "인증이 필요합니다."),
    FORBIDDEN(HttpStatus.FORBIDDEN, "AUTH_002", "접근 권한이 없습니다."),

    BOOKING_NOT_FOUND(HttpStatus.NOT_FOUND, "BOOKING_001", "예매 정보를 찾을 수 없습니다."),
    BOOKING_ALREADY_CANCELLED(HttpStatus.BAD_REQUEST, "BOOKING_002", "이미 취소된 예매입니다."),
    PAID_BOOKING_MUST_BE_REFUNDED(HttpStatus.BAD_REQUEST, "BOOKING_003", "결제 완료 예매는 환불로 처리해야 합니다."),
    ONLY_PENDING_BOOKINGS_CAN_BE_CANCELLED(HttpStatus.BAD_REQUEST, "BOOKING_004", "대기 상태 예매만 취소할 수 있습니다."),
    ONLY_PENDING_BOOKINGS_CAN_BE_PAID(HttpStatus.BAD_REQUEST, "BOOKING_005", "대기 상태 예매만 결제할 수 있습니다."),
    ONLY_PAID_BOOKINGS_CAN_BE_REFUNDED(HttpStatus.BAD_REQUEST, "BOOKING_006", "결제 완료 예매만 환불할 수 있습니다."),
    BOOKING_TICKET_MISSING(HttpStatus.CONFLICT, "BOOKING_007", "예매에 연결된 티켓 정보를 확인할 수 없습니다."),

    TICKET_NOT_FOUND(HttpStatus.NOT_FOUND, "TICKET_001", "티켓 정보를 찾을 수 없습니다."),
    TICKET_NOT_FOR_SALE(HttpStatus.BAD_REQUEST, "TICKET_002", "현재 판매 가능한 티켓이 아닙니다."),
    INSUFFICIENT_TICKET_QUANTITY(HttpStatus.BAD_REQUEST, "TICKET_003", "예매 가능한 티켓 수량이 부족합니다."),
    PERFORMANCE_DATE_MISSING(HttpStatus.CONFLICT, "TICKET_004", "공연일 정보를 확인할 수 없습니다."),
    TICKET_ALREADY_USED(HttpStatus.BAD_REQUEST, "TICKET_005", "이미 사용 처리된 티켓입니다."),
    ISSUED_TICKET_NOT_FOUND(HttpStatus.NOT_FOUND, "TICKET_006", "발급 티켓 정보를 찾을 수 없습니다."),

    PAYMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "PAYMENT_001", "결제 정보를 찾을 수 없습니다."),
    PAYMENT_ALREADY_EXISTS(HttpStatus.CONFLICT, "PAYMENT_002", "이미 결제된 예매입니다."),
    PAYMENT_ALREADY_REFUNDED(HttpStatus.BAD_REQUEST, "PAYMENT_003", "이미 환불된 결제입니다."),
    ONLY_SUCCESSFUL_PAYMENTS_CAN_BE_REFUNDED(HttpStatus.BAD_REQUEST, "PAYMENT_004", "성공한 결제만 환불할 수 있습니다."),
    PAYMENT_BOOKING_MISSING(HttpStatus.CONFLICT, "PAYMENT_005", "결제에 연결된 예매 정보를 확인할 수 없습니다."),
    REFUND_AFTER_PERFORMANCE_NOT_ALLOWED(HttpStatus.BAD_REQUEST, "PAYMENT_006", "공연일 이후에는 환불할 수 없습니다."),
    SAME_DAY_CANCELLATION_NOT_ALLOWED(HttpStatus.BAD_REQUEST, "PAYMENT_007", "공연 당일은 취소 및 환불이 불가합니다."),

    BOARD_NOT_FOUND(HttpStatus.NOT_FOUND, "BOARD_001", "게시글을 찾을 수 없습니다."),
    BOARD_FORBIDDEN(HttpStatus.FORBIDDEN, "BOARD_002", "게시글 작성자만 수정 또는 삭제할 수 있습니다."),

    COMMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "COMMENT_001", "댓글을 찾을 수 없습니다."),
    PARENT_COMMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "COMMENT_002", "부모 댓글을 찾을 수 없습니다."),
    COMMENT_FORBIDDEN(HttpStatus.FORBIDDEN, "COMMENT_003", "댓글 작성자만 수정 또는 삭제할 수 있습니다."),

    ATTACHMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "FILE_001", "첨부파일 정보를 찾을 수 없습니다."),
    FILE_UPLOAD_INIT_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "FILE_002", "업로드 디렉터리를 준비하지 못했습니다."),
    FILE_STORE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "FILE_003", "파일 저장에 실패했습니다."),
    FILE_DELETE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "FILE_004", "파일 삭제에 실패했습니다."),

    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "COMMON_001", "서버 내부 오류가 발생했습니다.");

    private final HttpStatus httpStatus;
    private final String code;
    private final String message;
}
