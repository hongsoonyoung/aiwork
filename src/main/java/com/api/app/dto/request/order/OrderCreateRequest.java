package com.api.app.dto.request.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * 주문 생성 요청 DTO
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreateRequest {

    @NotNull(message = "주문번호를 입력해주세요")
    private String ordNo;  // 주문번호 (PG 인증 전에 이미 채번됨)

    @NotEmpty(message = "장바구니 상품을 선택해주세요")
    private List<Long> cartNos;

    @NotNull(message = "수령인명을 입력해주세요")
    private String rcvrNm;

    @NotNull(message = "수령인 전화번호를 입력해주세요")
    private String rcvrTelNo;

    @NotNull(message = "배송지 주소를 입력해주세요")
    private String dlvyAddr;

    private String dlvyAddrDtl;

    @NotNull(message = "우편번호를 입력해주세요")
    private String dlvyZipCd;

    private String dlvyMsg;

    @NotEmpty(message = "결제수단을 선택해주세요")
    @Valid
    private List<PaymentMethodRequest> payments;  // 결제수단 리스트 (카드 + 적립금 조합 가능)
}
