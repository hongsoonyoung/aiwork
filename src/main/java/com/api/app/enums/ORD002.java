package com.api.app.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 주문 상태 코드 (ORD002)
 * 주문의 진행 상태를 나타냅니다.
 */
@Getter
@RequiredArgsConstructor
public enum ORD002 {

    ORDER_COMPLETE("10", "주문완료"),
    PAYMENT_COMPLETE("20", "결제완료"),
    PRODUCT_PREPARE("30", "상품준비중"),
    SHIPPING("40", "배송중"),
    DELIVERY_COMPLETE("50", "배송완료"),
    PURCHASE_CONFIRM("60", "구매확정"),
    CANCEL_COMPLETE("70", "취소완료"),
    RETURN_REQUEST("80", "반품요청"),
    RETURN_COMPLETE("90", "반품완료");

    private final String code;
    private final String description;

    /**
     * 코드로 Enum 찾기
     */
    public static ORD002 findByCode(String code) {
        for (ORD002 value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("유효하지 않은 주문상태 코드: " + code);
    }
}
