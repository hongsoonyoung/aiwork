package com.eclat.petal.payment.service;

import com.eclat.petal.payment.dto.PgPaymentRequest;
import com.eclat.petal.payment.dto.PgPaymentResponse;

/**
 * PG 공통 인터페이스
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
public interface PgService {

    /**
     * PG사 코드 반환
     * @return PG사 코드 (TOSS, INICIS, NICEPAY)
     */
    String getPgCode();

    /**
     * 결제 준비 (결제창 호출을 위한 정보 생성)
     * @param request 결제 요청 정보
     * @return 결제 응답 정보 (결제창 URL 등)
     */
    PgPaymentResponse preparePayment(PgPaymentRequest request);

    /**
     * 결제 승인
     * @param paymentKey PG사에서 발급한 결제 키
     * @param ordNo 주문번호
     * @param amount 결제 금액
     * @return 승인 결과
     */
    PgPaymentResponse approvePayment(String paymentKey, String ordNo, String amount);

    /**
     * 결제 취소
     * @param paymentKey PG사에서 발급한 결제 키
     * @param cancelReason 취소 사유
     * @return 취소 결과
     */
    PgPaymentResponse cancelPayment(String paymentKey, String cancelReason);
}
