package com.api.app.strategy.payment.method;

import com.api.app.dto.processing.order.OrderProcessingData;
import com.api.app.dto.request.order.PaymentMethodRequest;

/**
 * 결제수단 전략 인터페이스
 * 카드/적립금 등 결제수단별 처리를 전략 패턴으로 구현합니다.
 */
public interface PaymentMethodStrategy {

    /**
     * 결제방식 코드 반환
     */
    String getPaymentMethodCode();

    /**
     * 결제 데이터 생성 (승인 없이 엔티티만 생성)
     * @param data 주문 처리 데이터
     * @param paymentRequest 결제수단 요청 정보
     */
    void createPaymentData(OrderProcessingData data, PaymentMethodRequest paymentRequest);

    /**
     * 결제 승인 처리 (PG 승인 + 데이터 업데이트)
     * @param data 주문 처리 데이터
     * @param paymentRequest 결제수단 요청 정보
     */
    void approvePayment(OrderProcessingData data, PaymentMethodRequest paymentRequest);

    /**
     * 결제 취소 (환불)
     * @param payNo 결제번호
     * @param cancelAmount 취소금액
     * @param cancelReason 취소사유
     */
    void cancelPayment(Long payNo, String cancelAmount, String cancelReason);
}
