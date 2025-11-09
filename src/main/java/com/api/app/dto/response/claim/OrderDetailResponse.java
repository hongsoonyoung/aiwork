package com.api.app.dto.response.claim;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 주문상세 조회 Response
 * PRD 2.5.1 주문상세 요구사항
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "주문상세 조회 응답")
public class OrderDetailResponse {

    @Schema(description = "주문 기본 정보")
    private OrderInfo orderInfo;

    @Schema(description = "상품 목록")
    private List<ProductInfo> products;

    @Schema(description = "배송지 정보")
    private DeliveryInfo deliveryInfo;

    @Schema(description = "결제 정보")
    private PaymentInfo paymentInfo;

    /**
     * 주문 기본 정보
     */
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "주문 기본 정보")
    public static class OrderInfo {
        @Schema(description = "주문번호", example = "20251108O000001")
        private String ordNo;

        @Schema(description = "주문일시", example = "2025-11-08T10:00:00")
        private LocalDateTime ordDtm;

        @Schema(description = "주문상태코드", example = "10")
        private String ordStatCd;

        @Schema(description = "주문상태명", example = "주문완료")
        private String ordStatNm;

        @Schema(description = "총주문금액", example = "50000")
        private BigDecimal totOrdAmt;

        @Schema(description = "총할인금액", example = "5000")
        private BigDecimal totDcAmt;

        @Schema(description = "총배송비", example = "3000")
        private BigDecimal totDlvyFee;

        @Schema(description = "최종결제금액", example = "48000")
        private BigDecimal finalPayAmt;
    }

    /**
     * 상품 정보
     */
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "주문 상품 정보")
    public static class ProductInfo {
        @Schema(description = "주문상세순번", example = "1")
        private Integer ordDtlSeq;

        @Schema(description = "주문상품순번", example = "1")
        private String ordGoodsSeq;

        @Schema(description = "주문처리순번", example = "1")
        private String ordProcSeq;

        @Schema(description = "상품번호", example = "1")
        private Long prodNo;

        @Schema(description = "상품명", example = "테스트 상품")
        private String prodNm;

        @Schema(description = "주문수량", example = "2")
        private Integer ordQty;

        @Schema(description = "취소수량", example = "0")
        private Integer cancelQty;

        @Schema(description = "반품수량", example = "0")
        private Integer returnQty;

        @Schema(description = "주문단가", example = "25000")
        private BigDecimal ordUprc;

        @Schema(description = "주문금액", example = "50000")
        private BigDecimal ordAmt;

        @Schema(description = "할인금액", example = "5000")
        private BigDecimal dcAmt;

        @Schema(description = "배송비", example = "3000")
        private BigDecimal dlvyFee;

        @Schema(description = "결제금액", example = "48000")
        private BigDecimal payAmt;

        @Schema(description = "주문내역구분코드", example = "10")
        private String ordDtlGbCd;

        @Schema(description = "주문내역구분명", example = "주문")
        private String ordDtlGbNm;

        @Schema(description = "주문상세상태코드", example = "10")
        private String ordDtlStatCd;

        @Schema(description = "주문상세상태명", example = "주문완료")
        private String ordDtlStatNm;

        @Schema(description = "취소가능여부", example = "true")
        private Boolean cancellable;

        @Schema(description = "반품가능여부", example = "false")
        private Boolean returnable;

        @Schema(description = "교환가능여부", example = "false")
        private Boolean exchangeable;

        @Schema(description = "취소가능수량", example = "2")
        private Integer availableCancelQty;
    }

    /**
     * 배송지 정보
     */
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "배송지 정보")
    public static class DeliveryInfo {
        @Schema(description = "배송순번", example = "1")
        private Integer dlvySeq;

        @Schema(description = "수령인명", example = "홍길동")
        private String rcvrNm;

        @Schema(description = "수령인전화번호", example = "010-1234-5678")
        private String rcvrTelNo;

        @Schema(description = "배송지주소", example = "서울시 강남구 테헤란로 123")
        private String dlvyAddr;

        @Schema(description = "배송지상세주소", example = "101동 101호")
        private String dlvyAddrDtl;

        @Schema(description = "배송지우편번호", example = "06234")
        private String dlvyZipCd;

        @Schema(description = "배송메시지", example = "문 앞에 놓아주세요")
        private String dlvyMsg;

        @Schema(description = "배송지변경가능여부", example = "true")
        private Boolean changeable;
    }

    /**
     * 결제 정보
     */
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "결제 정보")
    public static class PaymentInfo {
        @Schema(description = "결제 수단별 목록")
        private List<PaymentMethodInfo> paymentMethods;

        @Schema(description = "상품금액", example = "50000")
        private BigDecimal productAmt;

        @Schema(description = "할인금액", example = "5000")
        private BigDecimal discountAmt;

        @Schema(description = "배송비", example = "3000")
        private BigDecimal deliveryFee;

        @Schema(description = "총결제금액", example = "48000")
        private BigDecimal totalPayAmt;

        @Schema(description = "총건수", example = "2")
        private Integer totalCnt;
    }

    /**
     * 결제 수단별 정보
     */
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "결제 수단별 정보")
    public static class PaymentMethodInfo {
        @Schema(description = "결제번호", example = "1")
        private Long payNo;

        @Schema(description = "결제방식코드", example = "10")
        private String payMthCd;

        @Schema(description = "결제방식명", example = "카드")
        private String payMthNm;

        @Schema(description = "결제금액", example = "38000")
        private BigDecimal payAmt;

        @Schema(description = "환불가능금액", example = "38000")
        private BigDecimal rfdPsbAmt;

        @Schema(description = "결제상태코드", example = "10")
        private String payStatCd;

        @Schema(description = "결제상태명", example = "결제완료")
        private String payStatNm;

        @Schema(description = "결제일시", example = "2025-11-08T10:05:00")
        private LocalDateTime payDtm;
    }
}
