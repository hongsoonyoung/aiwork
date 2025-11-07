package com.api.app.strategy.payment;

import com.api.app.dto.processing.order.OrderProcessingData;

/**
 * 결제 전략 인터페이스
 * PG별 결제 처리를 전략 패턴으로 구현합니다.
 */
public interface PaymentStrategy {

    /**
     * PG사 코드 반환
     */
    String getPgCode();

    /**
     * PG 결제 승인 요청
     * @param data 주문 처리 데이터
     * @param paymentKey PG 결제 키
     * @param amount 승인 요청 금액
     */
    void approvePayment(OrderProcessingData data, String paymentKey, String amount);

    /**
     * PG 결제 취소 (망취소)
     * @param pgTrxId PG 거래 ID
     * @param cancelReason 취소 사유
     */
    void cancelPayment(String pgTrxId, String cancelReason);

    /**
     * PG 부분 취소
     * @param pgTrxId PG 거래 ID
     * @param cancelAmount 취소 금액
     * @param cancelReason 취소 사유
     */
    void partialCancelPayment(String pgTrxId, String cancelAmount, String cancelReason);
}
