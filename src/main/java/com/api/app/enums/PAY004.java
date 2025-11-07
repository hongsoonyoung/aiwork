package com.api.app.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 결제 로그 코드 (PAY004)
 * PG 거래 로그의 종류를 나타냅니다.
 */
@Getter
@RequiredArgsConstructor
public enum PAY004 {

    PAYMENT("10", "결제"),
    APPROVE("20", "승인"),
    NETWORK_CANCEL("30", "망취소"),
    CANCEL("40", "취소"),
    PARTIAL_CANCEL("50", "부분취소");

    private final String code;
    private final String description;

    /**
     * 코드로 Enum 찾기
     */
    public static PAY004 findByCode(String code) {
        for (PAY004 value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("유효하지 않은 결제로그 코드: " + code);
    }
}
