package com.api.app.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * PG사 코드 (PAY005)
 * 지원하는 PG사를 나타냅니다.
 */
@Getter
@RequiredArgsConstructor
public enum PAY005 {

    TOSS("10", "토스페이먼츠", 100),
    INICIS("20", "이니시스", 80),
    NICEPAY("30", "나이스페이", 60);

    private final String code;
    private final String description;
    private final Integer weight; // PG 가중치

    /**
     * 코드로 Enum 찾기
     */
    public static PAY005 findByCode(String code) {
        for (PAY005 value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("유효하지 않은 PG사 코드: " + code);
    }

    /**
     * 가중치로 PG사 선택 (가장 높은 가중치)
     */
    public static PAY005 selectByWeight() {
        PAY005 selected = TOSS;
        for (PAY005 pg : values()) {
            if (pg.getWeight() > selected.getWeight()) {
                selected = pg;
            }
        }
        return selected;
    }
}
