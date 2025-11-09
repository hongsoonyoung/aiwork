package com.api.app.dto.response.cart;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 장바구니 조회 응답 DTO
 * PRD 2.3.2 장바구니 조회 요구사항
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "장바구니 조회 응답")
public class CartResponse {

    @Schema(description = "장바구니 상품 목록")
    private List<CartItem> cartItems;

    @Schema(description = "결제 예정 금액 정보")
    private PaymentSummary paymentSummary;

    /**
     * 장바구니 상품
     */
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "장바구니 상품")
    public static class CartItem {
        @Schema(description = "장바구니번호", example = "1")
        private Long cartNo;

        @Schema(description = "상품번호", example = "1")
        private Long prodNo;

        @Schema(description = "상품명", example = "테스트 상품")
        private String prodNm;

        @Schema(description = "상품 이미지 URL")
        private String prodImgUrl;

        @Schema(description = "판매가", example = "25000")
        private BigDecimal salePrc;

        @Schema(description = "할인가", example = "20000")
        private BigDecimal dcPrc;

        @Schema(description = "수량", example = "2")
        private Integer qty;

        @Schema(description = "배송비", example = "3000")
        private BigDecimal dlvyFee;

        @Schema(description = "재고수량", example = "50")
        private Integer stockQty;

        @Schema(description = "품절여부", example = "false")
        private Boolean soldOut;
    }

    /**
     * 결제 예정 금액 정보
     */
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "결제 예정 금액 정보")
    public static class PaymentSummary {
        @Schema(description = "상품금액", example = "50000")
        private BigDecimal productAmt;

        @Schema(description = "상품할인금액", example = "5000")
        private BigDecimal discountAmt;

        @Schema(description = "배송비", example = "3000")
        private BigDecimal deliveryFee;

        @Schema(description = "총 금액", example = "48000")
        private BigDecimal totalAmt;

        @Schema(description = "총 건수", example = "2")
        private Integer totalCnt;
    }
}
