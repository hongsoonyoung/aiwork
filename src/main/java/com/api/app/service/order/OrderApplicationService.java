package com.api.app.service.order;

import com.api.app.domain.order.OrderDomainService;
import com.api.app.domain.payment.PaymentDomainService;
import com.api.app.dto.processing.order.OrderProcessingData;
import com.api.app.dto.request.order.OrderCreateRequest;
import com.api.app.dto.response.order.OrderCreateResponse;
import com.api.app.repository.order.OrderRepository;
import com.api.app.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 주문 Application Service
 * 비즈니스 프로세스의 오케스트레이션만 담당합니다.
 * 실제 비즈니스 로직은 Domain Service에 위임합니다.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class OrderApplicationService {

    private final OrderDomainService orderDomainService;
    private final PaymentDomainService paymentDomainService;
    private final OrderRepository orderRepository;
    private final OrderPostProcessingService orderPostProcessingService;

    /**
     * 주문번호 생성
     */
    public String generateOrderNo() {
        String ordNo = orderRepository.generateOrderNo();
        log.info("주문번호 생성: {}", ordNo);
        return ordNo;
    }

    /**
     * 주문 생성 (PRD 2.4.3 주문 생성 프로세스 준수)
     * Domain Service에 오케스트레이션만 수행합니다.
     * 주문번호는 이미 Request에 포함되어 있습니다 (PG 인증 전에 채번됨).
     */
    @Transactional
    public OrderCreateResponse createOrder(OrderCreateRequest request) {
        Long mbrNo = SecurityUtil.getCurrentMemberNo();
        String ordNo = request.getOrdNo();

        // 1. ProcessingData 객체 생성
        OrderProcessingData data = new OrderProcessingData(request, mbrNo);
        data.setOrdNo(ordNo);
        data.setPaymentRequests(request.getPayments());

        try {
            // 2. 주문 데이터 유효성 체크 (상품정보, 재고, 배송지, 장바구니 통합 검증)
            orderDomainService.validateOrderData(data);

            // 3. 주문 데이터 생성 (기본정보 + 상세 + 배송지)
            orderDomainService.createOrderData(data);

            // 4. 결제 데이터 생성 (승인 전)
            paymentDomainService.createPaymentData(data);

            // 5. 1차 금액 일치 여부 검증 (결제 승인 전)
            orderDomainService.validatePaymentAmount(data);

            // 6. 결제 승인 처리
            paymentDomainService.approvePayments(data);

            // 7. 2차 금액 일치 여부 검증 (결제 승인 후, DB 데이터 기준)
            orderDomainService.validatePaymentAmountAfterApproval(data);

            // 8. 재고 차감
            orderDomainService.decreaseStock(data);

            // 9. 주문 후처리 (트랜잭션 분리 - 별도 서비스)
            orderPostProcessingService.completeOrderPostProcessing(ordNo, request.getCartNos());

            return data.toResponse();

        } catch (Exception e) {
            log.error("주문 생성 실패: mbrNo={}, ordNo={}", mbrNo, ordNo, e);

            // PG 결제 망취소 (Payment Domain Service에 위임)
            if (data.hasPgPayments()) {
                log.warn("주문 생성 실패로 인한 PG 결제 망취소: ordNo={}", ordNo);
                paymentDomainService.rollbackPgPayments(data);
            }

            throw e;
        }
    }
}
