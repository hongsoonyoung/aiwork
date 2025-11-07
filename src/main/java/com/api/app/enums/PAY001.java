package com.api.app.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 결제 구분 코드 (PAY001)
 * 결제 프로세스의 단계를 나타냅니다.
 */
@Getter
@RequiredArgsConstructor
public enum PAY001 {

    AUTH_REQUEST("10", "인증요청"),
    APPROVE_REQUEST("20", "승인요청"),
    APPROVE_COMPLETE("30", "승인완료"),
    CANCEL_REQUEST("40", "취소요청"),
    CANCEL_COMPLETE("50", "취소완료");

    private final String code;
    private final String description;

    /**
     * 코드로 Enum 찾기
     */
    public static PAY001 findByCode(String code) {
        for (PAY001 value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("유효하지 않은 결제구분 코드: " + code);
    }
}
