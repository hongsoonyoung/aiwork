package com.api.app.domain.payment;

import com.api.app.dto.processing.order.OrderProcessingData;
import com.api.app.dto.request.order.PaymentMethodRequest;
import com.api.app.strategy.payment.method.PaymentMethodStrategy;
import com.api.app.strategy.payment.method.PaymentMethodStrategyFactory;
import com.api.app.strategy.payment.pg.PgPaymentStrategy;
import com.api.app.strategy.payment.pg.PgPaymentStrategyFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 결제 Domain Service
 * 결제 도메인의 핵심 비즈니스 로직을 처리합니다.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentDomainService {

    private final PaymentMethodStrategyFactory paymentMethodStrategyFactory;
    private final PgPaymentStrategyFactory pgPaymentStrategyFactory;

    /**
     * 결제 처리 (데이터 생성 + 승인)
     * Application Service에서 호출하는 통합 메서드입니다.
     */
    public void processPayments(OrderProcessingData data) {
        log.debug("결제 처리 시작: ordNo={}", data.getOrdNo());

        // 1. 결제 데이터 생성
        createPaymentData(data);

        // 2. 결제 승인
        approvePayments(data);

        log.debug("결제 처리 완료: ordNo={}", data.getOrdNo());
    }

    /**
     * 결제 데이터 생성 (승인 없이 엔티티만 생성)
     * ProcessingData에 담긴 결제수단 리스트를 순회하면서 결제 엔티티를 생성합니다.
     */
    public void createPaymentData(OrderProcessingData data) {
        log.debug("결제 데이터 생성 시작: ordNo={}, 결제수단 수={}", data.getOrdNo(), data.getPaymentRequests().size());

        for (PaymentMethodRequest paymentRequest : data.getPaymentRequests()) {
            log.debug("결제 데이터 생성: payMthCd={}, amount={}",
                paymentRequest.getPayMthCd(), paymentRequest.getAmount());

            // 전략 패턴: 결제수단별 전략 선택 및 실행
            PaymentMethodStrategy strategy = paymentMethodStrategyFactory.getStrategy(paymentRequest.getPayMthCd());
            strategy.createPaymentData(data, paymentRequest);
        }

        log.debug("결제 데이터 생성 완료: ordNo={}", data.getOrdNo());
    }

    /**
     * 결제 승인 처리
     * ProcessingData에 담긴 결제수단 리스트를 순회하면서 PG 승인 및 데이터 업데이트를 수행합니다.
     */
    public void approvePayments(OrderProcessingData data) {
        log.debug("결제 승인 처리 시작: ordNo={}, 결제수단 수={}", data.getOrdNo(), data.getPaymentRequests().size());

        for (PaymentMethodRequest paymentRequest : data.getPaymentRequests()) {
            log.debug("결제 승인: payMthCd={}, amount={}",
                paymentRequest.getPayMthCd(), paymentRequest.getAmount());

            // 전략 패턴: 결제수단별 전략 선택 및 실행
            PaymentMethodStrategy strategy = paymentMethodStrategyFactory.getStrategy(paymentRequest.getPayMthCd());
            strategy.approvePayment(data, paymentRequest);
        }

        log.debug("결제 승인 처리 완료: ordNo={}", data.getOrdNo());
    }

    /**
     * PG 결제 망취소
     * 주문 생성 실패 시 이미 승인된 PG 결제를 취소합니다.
     */
    public void rollbackPgPayments(OrderProcessingData data) {
        log.warn("PG 결제 망취소 시작: ordNo={}, PG 건수={}", data.getOrdNo(), data.getPgInfoList().size());

        for (OrderProcessingData.PgInfo pgInfo : data.getPgInfoList()) {
            try {
                PgPaymentStrategy pgStrategy = pgPaymentStrategyFactory.getStrategy(pgInfo.getPgCd());
                pgStrategy.cancelPayment(pgInfo.getPgTrxId(), "0", "주문 생성 실패로 인한 자동 취소");
                log.info("PG 망취소 성공: pgTrxId={}, pgCd={}", pgInfo.getPgTrxId(), pgInfo.getPgCd());
            } catch (Exception e) {
                log.error("PG 망취소 실패: pgTrxId={}, pgCd={}", pgInfo.getPgTrxId(), pgInfo.getPgCd(), e);
                // 망취소 실패는 별도 처리 필요 (알림, 수동 처리 등)
            }
        }

        log.warn("PG 결제 망취소 완료: ordNo={}", data.getOrdNo());
    }
}
