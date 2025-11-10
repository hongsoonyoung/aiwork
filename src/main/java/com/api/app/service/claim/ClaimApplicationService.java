package com.api.app.service.claim;

import com.api.app.domain.claim.ClaimDomainService;
import com.api.app.dto.processing.claim.ClaimProcessingData;
import com.api.app.dto.request.claim.OrderCancelRequest;
import com.api.app.dto.response.claim.OrderCancelResponse;
import com.api.app.dto.response.claim.OrderDetailResponse;
import com.api.app.dto.response.claim.OrderListResponse;
import com.api.app.repository.claim.ClaimRepository;
import com.api.app.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 클레임 Application Service
 * 비즈니스 프로세스의 오케스트레이션만 담당합니다.
 * 실제 비즈니스 로직은 Domain Service에 위임합니다.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ClaimApplicationService {

    private final ClaimDomainService claimDomainService;
    private final ClaimRepository claimRepository;

    /**
     * 주문 목록 조회
     * 회원의 전체 주문 목록을 조회합니다.
     */
    public List<OrderListResponse> getOrderList() {
        Long mbrNo = SecurityUtil.getCurrentMemberNo();
        log.info("주문 목록 조회 시작: mbrNo={}", mbrNo);

        List<OrderListResponse> orders = claimRepository.selectOrderList(mbrNo);

        log.info("주문 목록 조회 완료: mbrNo={}, 주문수={}", mbrNo, orders.size());
        return orders;
    }

    /**
     * 주문상세 조회
     * PRD 2.5.1 주문상세 요구사항
     */
    public OrderDetailResponse getOrderDetail(String ordNo) {
        Long mbrNo = SecurityUtil.getCurrentMemberNo();
        log.info("주문상세 조회 시작: ordNo={}, mbrNo={}", ordNo, mbrNo);

        // 1. 주문 기본 정보 조회
        OrderDetailResponse.OrderInfo orderInfo = claimRepository.selectOrderInfo(ordNo, mbrNo);
        if (orderInfo == null) {
            throw new com.api.app.common.exception.ApiException(
                com.api.app.common.exception.ErrorCode.ORDER_NOT_FOUND,
                "주문 정보를 찾을 수 없습니다."
            );
        }

        // 2. 주문 상품 목록 조회
        List<OrderDetailResponse.ProductInfo> products = claimRepository.selectOrderProducts(ordNo);

        // 3. 배송지 정보 조회
        OrderDetailResponse.DeliveryInfo deliveryInfo = claimRepository.selectOrderDelivery(ordNo);

        // 4. 결제 정보 조회
        OrderDetailResponse.PaymentInfo paymentInfo = claimRepository.selectOrderPaymentInfo(ordNo);

        // 5. 결제 수단별 목록 조회
        List<OrderDetailResponse.PaymentMethodInfo> paymentMethods = claimRepository.selectPaymentMethods(ordNo);
        if (paymentInfo != null) {
            paymentInfo = OrderDetailResponse.PaymentInfo.builder()
                .paymentMethods(paymentMethods)
                .productAmt(paymentInfo.getProductAmt())
                .discountAmt(paymentInfo.getDiscountAmt())
                .deliveryFee(paymentInfo.getDeliveryFee())
                .totalPayAmt(paymentInfo.getTotalPayAmt())
                .totalCnt(paymentInfo.getTotalCnt())
                .build();
        }

        OrderDetailResponse response = OrderDetailResponse.builder()
            .orderInfo(orderInfo)
            .products(products)
            .deliveryInfo(deliveryInfo)
            .paymentInfo(paymentInfo)
            .build();

        log.info("주문상세 조회 완료: ordNo={}", ordNo);
        return response;
    }

    /**
     * 주문취소
     * PRD 2.5.3 주문취소 요구사항
     */
    @Transactional
    public OrderCancelResponse cancelOrder(OrderCancelRequest request) {
        Long mbrNo = SecurityUtil.getCurrentMemberNo();
        log.info("주문취소 시작: ordNo={}, mbrNo={}", request.getOrdNo(), mbrNo);

        // 1. ProcessingData 객체 생성
        ClaimProcessingData data = new ClaimProcessingData(request, mbrNo);

        // 2. 클레임번호 생성
        String clmNo = claimRepository.generateClaimNo();
        data.setClmNo(clmNo);
        log.info("클레임번호 생성: clmNo={}", clmNo);

        try {
            // 3. 주문 취소 데이터 유효성 검증
            claimDomainService.validateCancelData(data);

            // 4. 원주문 결제 정보 조회 및 환불 금액 계산
            claimDomainService.prepareRefundPayments(data);

            // 5. 클레임 주문 상세 데이터 생성 (원주문 업데이트 + 클레임 데이터 생성)
            claimDomainService.createClaimOrderDetails(data);

            // 6. 결제 환불 처리 (원결제 업데이트 + 클레임 결제 데이터 생성)
            claimDomainService.processRefundPayments(data);

            // 7. 재고 복구
            claimDomainService.restoreStock(data);

            OrderCancelResponse response = data.toResponse();
            log.info("주문취소 완료: clmNo={}, totalRefundAmt={}", clmNo, data.getTotalRefundAmt());
            return response;

        } catch (Exception e) {
            log.error("주문취소 실패: mbrNo={}, clmNo={}", mbrNo, clmNo, e);

            // TODO: PG 결제 망취소 처리 (필요시 구현)
            // if (data.hasPgPayments()) {
            //     log.warn("주문취소 실패로 인한 PG 결제 망취소: clmNo={}", clmNo);
            // }

            throw e;
        }
    }
}
