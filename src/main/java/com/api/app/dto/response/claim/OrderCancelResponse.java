package com.api.app.dto.response.claim;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 주문취소 응답 DTO
 * PRD 2.5.3 주문취소 요구사항
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "주문취소 응답")
public class OrderCancelResponse {

    @Schema(description = "클레임번호", example = "20251108C000001")
    private String clmNo;

    @Schema(description = "주문번호", example = "20251108O000001")
    private String ordNo;

    @Schema(description = "취소금액 정보")
    private CancelAmountInfo cancelAmountInfo;

    @Schema(description = "환불 정보 목록")
    private List<RefundInfo> refundInfos;

    /**
     * 취소금액 정보
     */
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "취소금액 정보")
    public static class CancelAmountInfo {
        @Schema(description = "취소상품금액", example = "50000")
        private BigDecimal cancelProductAmt;

        @Schema(description = "취소할인금액", example = "5000")
        private BigDecimal cancelDcAmt;

        @Schema(description = "취소배송비", example = "3000")
        private BigDecimal cancelDlvyFee;

        @Schema(description = "총환불금액", example = "48000")
        private BigDecimal totalRefundAmt;
    }

    /**
     * 환불 정보
     */
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "환불 정보")
    public static class RefundInfo {
        @Schema(description = "결제방식코드", example = "10")
        private String payMthCd;

        @Schema(description = "결제방식명", example = "카드")
        private String payMthNm;

        @Schema(description = "환불금액", example = "38000")
        private BigDecimal refundAmt;

        @Schema(description = "환불상태", example = "환불완료")
        private String refundStatus;
    }
}
