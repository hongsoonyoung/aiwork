package com.api.app.dto.processing.order;

import com.api.app.dto.request.order.OrderCreateRequest;
import com.api.app.dto.request.order.PaymentMethodRequest;
import com.api.app.dto.response.order.OrderCreateResponse;
import com.api.app.entity.order.OrderBase;
import com.api.app.entity.order.OrderDetail;
import com.api.app.entity.order.OrderDelivery;
import com.api.app.entity.payment.PaymentBase;
import com.api.app.enums.ORD001;
import com.api.app.enums.ORD002;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 주문 처리 데이터
 * Request를 가공하고 프로세스 중간 데이터를 보관하는 객체
 */
@Getter
public class OrderProcessingData {

    // 원본 Request
    private final OrderCreateRequest request;
    private final Long mbrNo;

    // 결제 요청 정보 (Request에서 추출)
    private List<PaymentMethodRequest> paymentRequests;

    // 주문 엔티티
    private String ordNo;
    private OrderBase orderBase;
    private final List<OrderDetail> orderDetails = new ArrayList<>();
    private OrderDelivery orderDelivery;

    // 결제 엔티티
    private final List<PaymentBase> payments = new ArrayList<>();

    // 계산된 금액
    private BigDecimal totOrdAmt = BigDecimal.ZERO;
    private BigDecimal totDcAmt = BigDecimal.ZERO;
    private BigDecimal totDlvyFee = BigDecimal.ZERO;
    private BigDecimal finalPayAmt = BigDecimal.ZERO;
    private BigDecimal usePointAmt = BigDecimal.ZERO;
    private BigDecimal cardPayAmt = BigDecimal.ZERO;

    // 검증 데이터
    private List<OrderItemValidation> validatedItems = new ArrayList<>();

    // PG 데이터 (망취소용)
    private final List<PgInfo> pgInfoList = new ArrayList<>();

    public OrderProcessingData(OrderCreateRequest request, Long mbrNo) {
        this.request = request;
        this.mbrNo = mbrNo;
    }

    /**
     * 결제 요청 정보 설정
     */
    public void setPaymentRequests(List<PaymentMethodRequest> paymentRequests) {
        this.paymentRequests = paymentRequests;
    }

    /**
     * PG 정보 추가 (망취소용)
     */
    public void addPgInfo(String pgTrxId, String pgCd) {
        pgInfoList.add(new PgInfo(pgTrxId, pgCd));
    }

    /**
     * PG 결제 존재 여부
     */
    public boolean hasPgPayments() {
        return !pgInfoList.isEmpty();
    }

    /**
     * PG 정보
     */
    @lombok.AllArgsConstructor
    @Getter
    public static class PgInfo {
        private String pgTrxId;
        private String pgCd;
    }

    /**
     * 주문번호 설정
     */
    public void setOrdNo(String ordNo) {
        this.ordNo = ordNo;
    }

    /**
     * 검증된 아이템 추가
     */
    public void addValidatedItem(OrderItemValidation item) {
        this.validatedItems.add(item);
        // 금액 누적
        this.totOrdAmt = this.totOrdAmt.add(item.getTotalProdAmt());
        this.totDcAmt = this.totDcAmt.add(item.getTotalDcAmt());
        this.totDlvyFee = this.totDlvyFee.add(item.getDlvyFee());
    }

    /**
     * 최종 결제 금액 계산
     */
    public void calculateFinalPayAmt() {
        this.finalPayAmt = totOrdAmt.subtract(totDcAmt).add(totDlvyFee).subtract(usePointAmt);
    }

    /**
     * 주문 기본 정보 생성
     */
    public void buildOrderBase() {
        this.orderBase = OrderBase.builder()
                .ordNo(ordNo)
                .mbrNo(mbrNo)
                .ordStatCd(ORD002.ORDER_COMPLETE.getCode())
                .totOrdAmt(totOrdAmt)
                .totDcAmt(totDcAmt)
                .totDlvyFee(totDlvyFee)
                .finalPayAmt(finalPayAmt)
                .sysRegId(String.valueOf(mbrNo))
                .sysModId(String.valueOf(mbrNo))
                .build();
    }

    /**
     * 주문 상세 추가
     */
    public void addOrderDetail(OrderDetail detail) {
        this.orderDetails.add(detail);
    }

    /**
     * 주문 배송지 생성
     */
    public void buildOrderDelivery() {
        this.orderDelivery = OrderDelivery.builder()
                .ordNo(ordNo)
                .dlvySeq(1)
                .rcvrNm(request.getRcvrNm())
                .rcvrTelNo(request.getRcvrTelNo())
                .dlvyAddr(request.getDlvyAddr())
                .dlvyAddrDtl(request.getDlvyAddrDtl())
                .dlvyZipCd(request.getDlvyZipCd())
                .dlvyMsg(request.getDlvyMsg())
                .sysRegId(String.valueOf(mbrNo))
                .sysModId(String.valueOf(mbrNo))
                .build();
    }

    /**
     * 결제 정보 추가
     */
    public void addPayment(PaymentBase payment) {
        this.payments.add(payment);
    }

    /**
     * Response로 변환
     */
    public OrderCreateResponse toResponse() {
        return OrderCreateResponse.builder()
                .ordNo(ordNo)
                .finalPayAmt(finalPayAmt)
                .ordStatCd(ORD002.ORDER_COMPLETE.getCode())
                .ordStatNm(ORD002.ORDER_COMPLETE.getDescription())
                .build();
    }

    /**
     * 주문 금액 검증
     */
    public boolean isAmountValid() {
        BigDecimal calculated = totOrdAmt.subtract(totDcAmt).add(totDlvyFee);
        BigDecimal paid = cardPayAmt.add(usePointAmt);
        return calculated.compareTo(paid) == 0 && calculated.compareTo(finalPayAmt.add(usePointAmt)) == 0;
    }

    /**
     * 주문 아이템 검증 정보
     */
    @Getter
    public static class OrderItemValidation {
        private final Long prodNo;
        private final String prodNm;
        private final Integer qty;
        private final BigDecimal salePrc;
        private final BigDecimal totalProdAmt;
        private final BigDecimal totalDcAmt;
        private final BigDecimal dlvyFee;
        private final Integer availableStock;

        public OrderItemValidation(Long prodNo, String prodNm, Integer qty, BigDecimal salePrc,
                                   BigDecimal totalProdAmt, BigDecimal totalDcAmt, BigDecimal dlvyFee,
                                   Integer availableStock) {
            this.prodNo = prodNo;
            this.prodNm = prodNm;
            this.qty = qty;
            this.salePrc = salePrc;
            this.totalProdAmt = totalProdAmt;
            this.totalDcAmt = totalDcAmt != null ? totalDcAmt : BigDecimal.ZERO;
            this.dlvyFee = dlvyFee;
            this.availableStock = availableStock;
        }

        public boolean hasEnoughStock() {
            return availableStock != null && availableStock >= qty;
        }
    }
}
