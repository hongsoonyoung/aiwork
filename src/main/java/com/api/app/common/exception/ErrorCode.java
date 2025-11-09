package com.api.app.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * 에러 코드 정의
 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // Common
    INVALID_INPUT_VALUE(HttpStatus.BAD_REQUEST, "C001", "잘못된 입력값입니다."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "C002", "서버 오류가 발생했습니다."),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "C003", "인증이 필요합니다."),
    DUPLICATE_DATA(HttpStatus.CONFLICT, "C004", "중복된 데이터입니다."),

    // Member
    MEMBER_NOT_FOUND(HttpStatus.NOT_FOUND, "MBR001", "회원을 찾을 수 없습니다."),
    ACCOUNT_LOCKED(HttpStatus.FORBIDDEN, "MBR002", "계정이 잠겼습니다."),
    ACCOUNT_INACTIVE(HttpStatus.FORBIDDEN, "MBR003", "비활성화된 계정입니다."),
    INVALID_PASSWORD(HttpStatus.UNAUTHORIZED, "MBR004", "비밀번호가 일치하지 않습니다."),

    // Cart
    CART_NOT_FOUND(HttpStatus.NOT_FOUND, "CART001", "장바구니 상품을 찾을 수 없습니다."),

    // Product
    PRODUCT_NOT_FOUND(HttpStatus.NOT_FOUND, "PROD001", "상품을 찾을 수 없습니다."),
    OUT_OF_STOCK(HttpStatus.BAD_REQUEST, "PROD002", "재고가 부족합니다."),

    // Order
    ORDER_NOT_FOUND(HttpStatus.NOT_FOUND, "ORD001", "주문을 찾을 수 없습니다."),

    // Payment
    INSUFFICIENT_POINT(HttpStatus.BAD_REQUEST, "PAY001", "적립금이 부족합니다."),
    PAYMENT_APPROVAL_FAILED(HttpStatus.BAD_REQUEST, "PAY002", "결제 승인에 실패했습니다."),
    PAYMENT_CANCEL_FAILED(HttpStatus.BAD_REQUEST, "PAY003", "결제 취소에 실패했습니다."),
    PAYMENT_AMOUNT_MISMATCH(HttpStatus.BAD_REQUEST, "PAY004", "결제 금액이 일치하지 않습니다."),
    PAYMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "PAY005", "결제 정보를 찾을 수 없습니다.");

    private final HttpStatus status;
    private final String code;
    private final String message;
}
