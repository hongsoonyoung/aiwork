package com.api.app.strategy.payment.pg;

/**
 * PG 결제 전략 인터페이스 (2차 전략)
 * PG사별 승인/취소 처리를 담당합니다.
 */
public interface PgPaymentStrategy {

    /**
     * PG사 코드 반환
     */
    String getPgCode();

    /**
     * PG 결제 승인 요청
     * @param ordNo 주문번호
     * @param paymentKey PG 결제 키
     * @param amount 승인 요청 금액
     * @return PG 거래 ID
     */
    String approvePayment(String ordNo, String paymentKey, String amount);

    /**
     * 승인번호 반환 (승인 후 호출)
     */
    String getApprovalNo();

    /**
     * PG 결제 취소
     * @param pgTrxId PG 거래 ID
     * @param cancelAmount 취소 금액
     * @param cancelReason 취소 사유
     */
    void cancelPayment(String pgTrxId, String cancelAmount, String cancelReason);
}
