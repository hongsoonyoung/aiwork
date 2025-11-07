package com.api.app.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 결제 상태 코드 (PAY003)
 * 결제의 현재 상태를 나타냅니다.
 */
@Getter
@RequiredArgsConstructor
public enum PAY003 {

    PAYMENT_WAITING("10", "결제대기"),
    PAYMENT_COMPLETE("20", "결제완료"),
    PAYMENT_FAIL("30", "결제실패"),
    REFUND_COMPLETE("40", "환불완료"),
    PARTIAL_REFUND("50", "부분환불");

    private final String code;
    private final String description;

    /**
     * 코드로 Enum 찾기
     */
    public static PAY003 findByCode(String code) {
        for (PAY003 value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("유효하지 않은 결제상태 코드: " + code);
    }
}
