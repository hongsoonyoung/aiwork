package com.eclat.petal.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.apache.ibatis.type.Alias;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 주문 상세 조회 응답
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@Alias("OrderDetailResponse")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "주문 상세 조회 응답")
public class OrderDetailResponse implements Serializable {

    private static final long serialVersionUID = 1234567890123456789L;

    @Schema(description = "주문번호", example = "20251028O000001")
    private String ordNo;

    @Schema(description = "주문일시", example = "2025-10-28T10:30:00")
    private LocalDateTime ordDtm;

    @Schema(description = "주문상태코드", example = "10")
    private String ordStatCd;

    @Schema(description = "주문상태명", example = "주문완료")
    private String ordStatNm;

    @Schema(description = "총 주문금액", example = "50000")
    private BigDecimal totOrdAmt;

    @Schema(description = "총 할인금액", example = "5000")
    private BigDecimal totDcAmt;

    @Schema(description = "총 배송비", example = "3000")
    private BigDecimal totDlvyFee;

    @Schema(description = "최종 결제금액", example = "48000")
    private BigDecimal finalPayAmt;

    @Schema(description = "수령인명", example = "홍길동")
    private String rcvrNm;

    @Schema(description = "수령인 전화번호", example = "01012345678")
    private String rcvrTelNo;

    @Schema(description = "배송지 주소", example = "서울시 강남구")
    private String dlvyAddr;

    @Schema(description = "배송지 상세주소", example = "101동 101호")
    private String dlvyAddrDtl;

    @Schema(description = "배송지 우편번호", example = "12345")
    private String dlvyZipCd;

    @Schema(description = "배송 메시지", example = "문 앞에 놔주세요")
    private String dlvyMsg;

    @Schema(description = "주문 상품 목록")
    private List<OrderProductInfo> products;

    @Schema(description = "결제 정보 목록")
    private List<PaymentInfo> payments;

    @Schema(description = "결제 정보 (단일, 하위 호환성)")
    private PaymentInfo payment;

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "주문 상품 정보")
    public static class OrderProductInfo implements Serializable {

        private static final long serialVersionUID = 1234567890123456789L;

        @Schema(description = "주문상세순번", example = "1")
        private Integer ordDtlSeq;

        @Schema(description = "주문상품순번", example = "1")
        private String ordGoodsSeq;

        @Schema(description = "주문처리순번", example = "1")
        private String ordProcSeq;

        @Schema(description = "주문상세구분코드", example = "10")
        private String ordDtlGbCd;

        @Schema(description = "상품번호", example = "1")
        private Long prodNo;

        @Schema(description = "상품명", example = "원피스")
        private String prodNm;

        @Schema(description = "주문수량", example = "2")
        private Integer ordQty;

        @Schema(description = "주문금액", example = "30000")
        private BigDecimal ordAmt;

        @Schema(description = "할인금액", example = "3000")
        private BigDecimal dcAmt;

        @Schema(description = "배송비", example = "3000")
        private BigDecimal dlvyFee;

        @Schema(description = "주문상세상태코드", example = "10")
        private String ordDtlStatCd;

        @Schema(description = "주문상세상태명", example = "주문완료")
        private String ordDtlStatNm;

        @Schema(description = "취소수량", example = "0")
        private Integer cnclQty;

        @Schema(description = "반품수량", example = "0")
        private Integer rtnQty;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "결제 정보")
    public static class PaymentInfo implements Serializable {

        private static final long serialVersionUID = 1234567890123456789L;

        @Schema(description = "결제번호", example = "1")
        private Long payNo;

        @Schema(description = "결제수단코드", example = "10")
        private String payMthdCd;

        @Schema(description = "결제수단명", example = "신용카드")
        private String payMthdNm;

        @Schema(description = "결제금액", example = "48000")
        private BigDecimal payAmt;

        @Schema(description = "결제상태코드", example = "10")
        private String payStatCd;

        @Schema(description = "결제상태명", example = "결제완료")
        private String payStatNm;

        @Schema(description = "결제일시", example = "2025-10-28T10:30:00")
        private LocalDateTime payDtm;

        @Schema(description = "PG 거래 ID", example = "PG202510280001")
        private String pgTrxId;

        @Schema(description = "PG 승인번호", example = "12345678")
        private String pgAprvNo;
    }
}
