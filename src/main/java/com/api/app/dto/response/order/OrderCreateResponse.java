package com.api.app.dto.response.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 주문 생성 응답 DTO
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreateResponse {

    private String ordNo;           // 주문번호
    private BigDecimal finalPayAmt; // 최종 결제 금액
    private String ordStatCd;       // 주문 상태 코드
    private String ordStatNm;       // 주문 상태명
}
