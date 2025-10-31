package com.eclat.petal.order.service;

import com.eclat.petal.order.dto.OrderCreateRequest;
import com.eclat.petal.order.dto.OrderCreateResponse;
import com.eclat.petal.order.dto.OrderDetailResponse;

import java.util.List;
import java.util.Map;

/**
 * 주문 Service
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
public interface OrderService {

    /**
     * 주문번호 생성 (PG 결제용)
     * @return 생성된 주문번호
     */
    String generateOrderNo();

    /**
     * 주문 생성 (전체 프로세스)
     * @param mbrNo 회원번호
     * @param request 주문 생성 요청
     * @return 주문 생성 결과
     */
    OrderCreateResponse createOrder(Long mbrNo, OrderCreateRequest request);

    /**
     * 주문 생성 (PG 승인 완료 후, 주문번호 지정)
     * @param mbrNo 회원번호
     * @param ordNo 주문번호 (PG 인증에 사용된 orderId)
     * @param request 주문 생성 요청
     * @param pgPaymentKey PG 결제 키
     * @param pgApprovalNo PG 승인 번호
     * @param pgTxId PG 거래 ID
     * @return 주문 생성 결과
     */
    OrderCreateResponse createOrderWithPgApproval(Long mbrNo, String ordNo, OrderCreateRequest request,
                                                   String pgPaymentKey, String pgApprovalNo, String pgTxId);

    /**
     * 주문 목록 조회
     * @param mbrNo 회원번호
     * @return 주문 목록
     */
    List<Map<String, Object>> getOrderList(Long mbrNo);

    /**
     * 주문 상세 조회
     * @param ordNo 주문번호
     * @param mbrNo 회원번호
     * @return 주문 상세 정보
     */
    OrderDetailResponse getOrderDetail(String ordNo, Long mbrNo);
}
