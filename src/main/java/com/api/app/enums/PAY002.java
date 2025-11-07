package com.api.app.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 결제 방식 코드 (PAY002)
 * 결제 수단을 나타냅니다.
 */
@Getter
@RequiredArgsConstructor
public enum PAY002 {

    CREDIT_CARD("10", "신용카드"),
    DEBIT_CARD("20", "체크카드"),
    POINT("30", "적립금"),
    BANK_TRANSFER("40", "계좌이체");

    private final String code;
    private final String description;

    /**
     * 코드로 Enum 찾기
     */
    public static PAY002 findByCode(String code) {
        for (PAY002 value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("유효하지 않은 결제방식 코드: " + code);
    }

    /**
     * 카드 결제 여부 확인
     */
    public boolean isCardPayment() {
        return this == CREDIT_CARD || this == DEBIT_CARD;
    }

    /**
     * 적립금 결제 여부 확인
     */
    public boolean isPointPayment() {
        return this == POINT;
    }
}
