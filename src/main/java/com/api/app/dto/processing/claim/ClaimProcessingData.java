package com.api.app.dto.processing.claim;

import com.api.app.dto.request.claim.OrderCancelRequest;
import com.api.app.dto.response.claim.OrderCancelResponse;
import com.api.app.entity.order.OrderDetail;
import com.api.app.entity.payment.PaymentBase;
import com.api.app.enums.ORD001;
import com.api.app.enums.ORD002;
import com.api.app.enums.PAY002;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 클레임 처리 데이터
 * OrderCancelRequest를 가공하고 프로세스 중간 데이터를 보관하는 객체
 */
@Getter
public class ClaimProcessingData {

    // 원본 Request
    private final OrderCancelRequest request;
    private final Long mbrNo;

    // 클레임 정보
    private String clmNo;
    private String ordNo;

    // 취소 주문 상세 목록
    private final List<OrderDetail> claimOrderDetails = new ArrayList<>();

    // 환불 결제 목록
    private final List<PaymentBase> refundPayments = new ArrayList<>();

    // 원주문 결제 정보
    private final List<PaymentBase> originalPayments = new ArrayList<>();

    // 금액 정보
    private BigDecimal totalCancelAmt = BigDecimal.ZERO;
    private BigDecimal totalCancelDcAmt = BigDecimal.ZERO;
    private BigDecimal totalCancelDlvyFee = BigDecimal.ZERO;
    private BigDecimal totalRefundAmt = BigDecimal.ZERO;

    // 환불 우선순위별 금액 (카드 -> 적립금)
    private BigDecimal cardRefundAmt = BigDecimal.ZERO;
    private BigDecimal pointRefundAmt = BigDecimal.ZERO;

    // PG 정보 (망취소용)
    private final List<PgInfo> pgInfoList = new ArrayList<>();

    public ClaimProcessingData(OrderCancelRequest request, Long mbrNo) {
        this.request = request;
        this.mbrNo = mbrNo;
        this.ordNo = request.getOrdNo();
    }

    /**
     * 클레임번호 설정
     */
    public void setClmNo(String clmNo) {
        this.clmNo = clmNo;
    }

    /**
     * 원주문 결제 정보 추가
     */
    public void addOriginalPayment(PaymentBase payment) {
        this.originalPayments.add(payment);
    }

    /**
     * 클레임 주문 상세 추가
     */
    public void addClaimOrderDetail(OrderDetail orderDetail) {
        this.claimOrderDetails.add(orderDetail);
    }

    /**
     * 취소 금액 계산
     */
    public void calculateCancelAmount(OrderDetail originalDetail, int cancelQty) {
        // 상품별 단가 계산 (할인 포함)
        BigDecimal unitPrice = originalDetail.getUnitPrice();
        BigDecimal unitDcAmt = (originalDetail.getDcAmt() != null ? originalDetail.getDcAmt() : BigDecimal.ZERO)
            .divide(BigDecimal.valueOf(originalDetail.getOrdQty()), 2, RoundingMode.HALF_UP);

        // 취소 금액 누적
        BigDecimal cancelProductAmt = unitPrice.multiply(BigDecimal.valueOf(cancelQty));
        BigDecimal cancelDc = unitDcAmt.multiply(BigDecimal.valueOf(cancelQty));

        this.totalCancelAmt = this.totalCancelAmt.add(cancelProductAmt);
        this.totalCancelDcAmt = this.totalCancelDcAmt.add(cancelDc);

        // 배송비는 전체 취소인 경우에만 포함
        if (isFullCancel(originalDetail, cancelQty)) {
            this.totalCancelDlvyFee = this.totalCancelDlvyFee.add(originalDetail.getDlvyFee() != null ? originalDetail.getDlvyFee() : BigDecimal.ZERO);
        }
    }

    /**
     * 전체 취소 여부
     */
    private boolean isFullCancel(OrderDetail originalDetail, int cancelQty) {
        int availableQty = originalDetail.getAvailableCancelQty();
        return cancelQty == availableQty;
    }

    /**
     * 최종 환불 금액 계산
     */
    public void calculateTotalRefundAmount() {
        this.totalRefundAmt = totalCancelAmt.subtract(totalCancelDcAmt).add(totalCancelDlvyFee);
    }

    /**
     * 환불 우선순위별 금액 계산
     * PRD 요구사항: 카드 -> 적립금 순서로 환불
     */
    public void calculateRefundByPriority() {
        BigDecimal remainingRefund = totalRefundAmt;

        // 1. 카드 결제 환불 우선 처리
        for (PaymentBase payment : originalPayments) {
            if (PAY002.CREDIT_CARD.getCode().equals(payment.getPayMthCd())) {
                if (remainingRefund.compareTo(BigDecimal.ZERO) <= 0) break;

                BigDecimal refundableAmt = payment.getRfdPsbAmt() != null ? payment.getRfdPsbAmt() : BigDecimal.ZERO;
                if (refundableAmt.compareTo(BigDecimal.ZERO) <= 0) continue;

                BigDecimal refundAmt = remainingRefund.min(refundableAmt);
                cardRefundAmt = cardRefundAmt.add(refundAmt);
                remainingRefund = remainingRefund.subtract(refundAmt);
            }
        }

        // 2. 적립금 환불
        for (PaymentBase payment : originalPayments) {
            if (PAY002.POINT.getCode().equals(payment.getPayMthCd())) {
                if (remainingRefund.compareTo(BigDecimal.ZERO) <= 0) break;

                BigDecimal refundableAmt = payment.getRfdPsbAmt() != null ? payment.getRfdPsbAmt() : BigDecimal.ZERO;
                if (refundableAmt.compareTo(BigDecimal.ZERO) <= 0) continue;

                BigDecimal refundAmt = remainingRefund.min(refundableAmt);
                pointRefundAmt = pointRefundAmt.add(refundAmt);
                remainingRefund = remainingRefund.subtract(refundAmt);
            }
        }
    }

    /**
     * 환불 결제 정보 추가
     */
    public void addRefundPayment(PaymentBase refundPayment) {
        this.refundPayments.add(refundPayment);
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
     * Response로 변환
     */
    public OrderCancelResponse toResponse() {
        // 취소금액 정보
        OrderCancelResponse.CancelAmountInfo cancelAmountInfo = OrderCancelResponse.CancelAmountInfo.builder()
            .cancelProductAmt(totalCancelAmt)
            .cancelDcAmt(totalCancelDcAmt)
            .cancelDlvyFee(totalCancelDlvyFee)
            .totalRefundAmt(totalRefundAmt)
            .build();

        // 환불 정보 목록
        List<OrderCancelResponse.RefundInfo> refundInfos = new ArrayList<>();

        if (cardRefundAmt.compareTo(BigDecimal.ZERO) > 0) {
            refundInfos.add(OrderCancelResponse.RefundInfo.builder()
                .payMthCd(PAY002.CREDIT_CARD.getCode())
                .payMthNm(PAY002.CREDIT_CARD.getDescription())
                .refundAmt(cardRefundAmt)
                .refundStatus("환불완료")
                .build());
        }

        if (pointRefundAmt.compareTo(BigDecimal.ZERO) > 0) {
            refundInfos.add(OrderCancelResponse.RefundInfo.builder()
                .payMthCd(PAY002.POINT.getCode())
                .payMthNm(PAY002.POINT.getDescription())
                .refundAmt(pointRefundAmt)
                .refundStatus("환불완료")
                .build());
        }

        return OrderCancelResponse.builder()
            .clmNo(clmNo)
            .ordNo(ordNo)
            .cancelAmountInfo(cancelAmountInfo)
            .refundInfos(refundInfos)
            .build();
    }
}
