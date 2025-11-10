package com.api.app.service.order;

import com.api.app.domain.order.OrderDomainService;
import com.api.app.domain.payment.PaymentDomainService;
import com.api.app.dto.processing.order.OrderProcessingData;
import com.api.app.dto.request.order.OrderCreateRequest;
import com.api.app.dto.response.cart.CartResponse;
import com.api.app.dto.response.order.OrderCreateResponse;
import com.api.app.dto.response.order.OrderSheetResponse;
import com.api.app.entity.member.MemberBase;
import com.api.app.repository.cart.CartRepository;
import com.api.app.repository.member.MemberRepository;
import com.api.app.repository.order.OrderRepository;
import com.api.app.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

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
    private final CartRepository cartRepository;
    private final MemberRepository memberRepository;

    /**
     * 주문서 조회
     * 장바구니 상품 + 회원 정보 + 적립금 정보를 조회하여 주문서 데이터를 구성합니다.
     */
    public OrderSheetResponse getOrderSheet(List<Long> cartNos) {
        Long mbrNo = SecurityUtil.getCurrentMemberNo();
        log.info("주문서 조회 시작: mbrNo={}, cartNos={}", mbrNo, cartNos);

        // 1. 장바구니 상품 조회
        List<CartResponse.CartItem> cartItems = cartRepository.selectCartList(mbrNo);
        List<CartResponse.CartItem> selectedItems = cartItems.stream()
            .filter(item -> cartNos.contains(item.getCartNo()))
            .toList();

        if (selectedItems.isEmpty()) {
            throw new IllegalArgumentException("선택한 장바구니 상품이 없습니다");
        }

        // 2. 회원 정보 조회
        MemberBase member = memberRepository.selectMemberByMbrNo(mbrNo);
        if (member == null) {
            throw new IllegalArgumentException("회원 정보를 찾을 수 없습니다");
        }

        // 3. 적립금 조회
        BigDecimal availPointAmt = memberRepository.selectMemberPoint(mbrNo);
        if (availPointAmt == null) {
            availPointAmt = BigDecimal.ZERO;
        }

        // 4. 금액 계산
        BigDecimal totalProdAmt = selectedItems.stream()
            .map(item -> item.getTotalProdAmt())
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalDcAmt = selectedItems.stream()
            .map(item -> item.getTotalDcAmt())
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalDlvyFee = selectedItems.stream()
            .map(item -> item.getDlvyFee())
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal finalPayAmt = totalProdAmt.subtract(totalDcAmt).add(totalDlvyFee);

        // 5. 응답 생성
        OrderSheetResponse response = OrderSheetResponse.builder()
            .mbrNo(mbrNo)
            .mbrNm(member.getMbrNm())
            .telNo(member.getMbrTelNo())
            .dlvyAddr(member.getAddrBase())
            .dlvyAddrDtl(member.getAddrDtl())
            .dlvyZipCd(member.getAddrZip())
            .products(selectedItems)
            .availPointAmt(availPointAmt)
            .totalProdAmt(totalProdAmt)
            .totalDcAmt(totalDcAmt)
            .totalDlvyFee(totalDlvyFee)
            .finalPayAmt(finalPayAmt)
            .build();

        log.info("주문서 조회 완료: mbrNo={}, 상품수={}", mbrNo, selectedItems.size());
        return response;
    }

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
