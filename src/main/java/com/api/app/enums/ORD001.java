package com.api.app.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 주문 구분 코드 (ORD001)
 * 주문/취소/반품/교환 등의 구분을 나타냅니다.
 */
@Getter
@RequiredArgsConstructor
public enum ORD001 {

    ORDER("10", "주문"),
    CANCEL("20", "취소"),
    RETURN("30", "반품"),
    EXCHANGE("40", "교환");

    private final String code;
    private final String description;

    /**
     * 코드로 Enum 찾기
     */
    public static ORD001 findByCode(String code) {
        for (ORD001 value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("유효하지 않은 주문구분 코드: " + code);
    }
}
