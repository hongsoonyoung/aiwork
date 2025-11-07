package com.api.app.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * PG 거래 상태 코드 (PAY006)
 */
@Getter
@RequiredArgsConstructor
public enum PAY006 {

    APPROVAL_COMPLETE("10", "승인완료"),
    CANCEL_COMPLETE("20", "취소완료"),
    PARTIAL_CANCEL_COMPLETE("30", "부분취소완료"),
    FAIL("99", "실패");

    private final String code;
    private final String description;

    /**
     * 코드로 Enum 찾기
     */
    public static PAY006 findByCode(String code) {
        for (PAY006 value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("유효하지 않은 PG 거래 상태 코드: " + code);
    }
}
