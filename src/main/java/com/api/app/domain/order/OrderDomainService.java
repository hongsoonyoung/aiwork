package com.api.app.domain.order;

import com.api.app.dto.processing.order.OrderProcessingData;
import com.api.app.entity.order.OrderDetail;
import com.api.app.entity.payment.PaymentBase;
import com.api.app.enums.ORD001;
import com.api.app.enums.ORD002;
import com.api.app.enums.PAY002;
import com.api.app.enums.PAY003;
import com.api.app.common.exception.ApiException;
import com.api.app.common.exception.ErrorCode;
import com.api.app.repository.order.OrderRepository;
import com.api.app.repository.product.ProductRepository;
import com.api.app.repository.cart.CartRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 주문 Domain Service
 * 주문 도메인의 핵심 비즈니스 로직을 처리합니다.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class OrderDomainService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;

    /**
     * 주문 데이터 유효성 검증 (통합)
     * PRD 요구사항: 상품정보, 재고, 배송지, 장바구니 검증을 한번에 수행
     */
    public void validateOrderData(OrderProcessingData data) {
        log.debug("주문 데이터 유효성 검증 시작: ordNo={}", data.getOrdNo());

        // 1. 배송지 정보 검증
        validateDeliveryInfo(data);

        // 2. 장바구니 상품 조회 및 검증
        List<Long> cartNos = data.getRequest().getCartNos();
        if (cartNos == null || cartNos.isEmpty()) {
            throw new ApiException(ErrorCode.INVALID_INPUT_VALUE, "장바구니 상품이 선택되지 않았습니다.");
        }

        List<OrderProcessingData.OrderItemValidation> cartItems = cartRepository.selectCartItemsForOrder(data.getMbrNo(), cartNos);
        if (cartItems.isEmpty()) {
            throw new ApiException(ErrorCode.CART_NOT_FOUND, "주문 가능한 장바구니 상품이 없습니다.");
        }

        // 3. 각 상품 검증 및 재고 확인
        for (OrderProcessingData.OrderItemValidation item : cartItems) {
            // 상품 정보 검증 (DB의 가격과 일치하는지)
            validateProductInfo(item);

            // 재고 검증
            if (!item.hasEnoughStock()) {
                throw new ApiException(ErrorCode.OUT_OF_STOCK,
                    String.format("상품 '%s'의 재고가 부족합니다. (주문수량: %d, 재고: %d)",
                        item.getProdNm(), item.getQty(), item.getAvailableStock()));
            }

            // 검증된 아이템 추가
            data.addValidatedItem(item);
        }

        // 4. 최종 결제 금액 계산
        data.calculateFinalPayAmt();

        // 5. 금액 검증
        if (!data.isAmountValid()) {
            throw new ApiException(ErrorCode.INVALID_INPUT_VALUE, "주문 금액과 결제 금액이 일치하지 않습니다.");
        }

        log.debug("주문 데이터 유효성 검증 완료: totOrdAmt={}, finalPayAmt={}",
            data.getTotOrdAmt(), data.getFinalPayAmt());
    }

    /**
     * 상품 정보 검증 (가격, 상태 등)
     */
    private void validateProductInfo(OrderProcessingData.OrderItemValidation item) {
        // DB에서 현재 상품 정보 조회
        BigDecimal currentPrice = productRepository.selectProductPrice(item.getProdNo());
        if (currentPrice == null) {
            throw new ApiException(ErrorCode.PRODUCT_NOT_FOUND, "상품을 찾을 수 없습니다: " + item.getProdNo());
        }

        // 가격 일치 여부 확인
        if (currentPrice.compareTo(item.getSalePrc()) != 0) {
            throw new ApiException(ErrorCode.INVALID_INPUT_VALUE,
                String.format("상품 '%s'의 가격이 변경되었습니다. 페이지를 새로고침해주세요.", item.getProdNm()));
        }
    }

    /**
     * 주문 데이터 생성 (Base + Details + Delivery 통합)
     * Application Service에서 한 번만 호출합니다.
     */
    public void createOrderData(OrderProcessingData data) {
        log.debug("주문 데이터 생성 시작: ordNo={}", data.getOrdNo());

        // 1. 주문 기본 정보 생성
        createOrderBase(data);

        // 2. 주문 상세 정보 생성
        createOrderDetails(data);

        // 3. 배송지 정보 생성
        createOrderDelivery(data);

        log.debug("주문 데이터 생성 완료: ordNo={}", data.getOrdNo());
    }

    /**
     * 주문 기본 정보 생성 (내부 메서드)
     */
    private void createOrderBase(OrderProcessingData data) {
        log.debug("주문 기본 정보 생성 시작: ordNo={}", data.getOrdNo());

        data.buildOrderBase();
        int inserted = orderRepository.insertOrderBase(data.getOrderBase());

        if (inserted == 0) {
            throw new ApiException(ErrorCode.INTERNAL_SERVER_ERROR, "주문 기본 정보 등록 실패");
        }

        log.debug("주문 기본 정보 생성 완료: ordNo={}", data.getOrdNo());
    }

    /**
     * 주문 상세 정보 생성
     */
    private void createOrderDetails(OrderProcessingData data) {
        log.debug("주문 상세 정보 생성 시작: ordNo={}, 상품수={}", data.getOrdNo(), data.getValidatedItems().size());

        int ordDtlSeq = 1;
        int ordGoodsSeq = 1;

        for (OrderProcessingData.OrderItemValidation item : data.getValidatedItems()) {
            OrderDetail detail = OrderDetail.builder()
                    .ordNo(data.getOrdNo())
                    .ordDtlSeq(ordDtlSeq++)
                    .ordGoodsSeq(String.valueOf(ordGoodsSeq++))
                    .ordProcSeq("1")
                    .prodNo(item.getProdNo())
                    .prodNm(item.getProdNm())
                    .ordQty(item.getQty())
                    .cancelQty(0)
                    .returnQty(0)
                    .ordUprc(item.getSalePrc())
                    .ordAmt(item.getTotalProdAmt())
                    .dcAmt(item.getTotalDcAmt())
                    .dlvyFee(item.getDlvyFee())
                    .payAmt(item.getTotalProdAmt().subtract(item.getTotalDcAmt()))
                    .ordDtlGbCd(ORD001.ORDER.getCode())
                    .ordDtlStatCd(ORD002.ORDER_COMPLETE.getCode())
                    .sysRegId(String.valueOf(data.getMbrNo()))
                    .sysModId(String.valueOf(data.getMbrNo()))
                    .build();

            int inserted = orderRepository.insertOrderDetail(detail);
            if (inserted == 0) {
                throw new ApiException(ErrorCode.INTERNAL_SERVER_ERROR, "주문 상세 정보 등록 실패");
            }

            data.addOrderDetail(detail);
        }

        log.debug("주문 상세 정보 생성 완료: ordNo={}", data.getOrdNo());
    }

    /**
     * 배송지 정보 생성
     */
    private void createOrderDelivery(OrderProcessingData data) {
        log.debug("배송지 정보 생성 시작: ordNo={}", data.getOrdNo());

        data.buildOrderDelivery();
        int inserted = orderRepository.insertOrderDelivery(data.getOrderDelivery());

        if (inserted == 0) {
            throw new ApiException(ErrorCode.INTERNAL_SERVER_ERROR, "배송지 정보 등록 실패");
        }

        log.debug("배송지 정보 생성 완료: ordNo={}", data.getOrdNo());
    }

    /**
     * 재고 차감
     */
    public void decreaseStock(OrderProcessingData data) {
        log.debug("재고 차감 시작: ordNo={}", data.getOrdNo());

        for (OrderDetail detail : data.getOrderDetails()) {
            int decreased = productRepository.decreaseStock(detail.getProdNo(), detail.getOrdQty());
            if (decreased == 0) {
                throw new ApiException(ErrorCode.OUT_OF_STOCK,
                    "재고 차감 실패 (동시성 문제): " + detail.getProdNm());
            }
            log.debug("재고 차감 완료: prodNo={}, qty={}", detail.getProdNo(), detail.getOrdQty());
        }

        log.debug("재고 차감 완료: ordNo={}", data.getOrdNo());
    }

    /**
     * 장바구니 주문 완료 처리
     */
    public void completeCartOrder(OrderProcessingData data) {
        log.debug("장바구니 주문 완료 처리 시작: ordNo={}", data.getOrdNo());

        for (Long cartNo : data.getRequest().getCartNos()) {
            cartRepository.updateCartOrdered(cartNo);
        }

        log.debug("장바구니 주문 완료 처리 완료: ordNo={}", data.getOrdNo());
    }

    /**
     * 배송지 정보 검증 (내부 메서드)
     */
    private void validateDeliveryInfo(OrderProcessingData data) {
        log.debug("배송지 정보 검증 시작: ordNo={}", data.getOrdNo());

        if (data.getRequest().getRcvrNm() == null || data.getRequest().getRcvrNm().isEmpty()) {
            throw new ApiException(ErrorCode.INVALID_INPUT_VALUE, "수령인 이름은 필수입니다.");
        }

        if (data.getRequest().getRcvrTelNo() == null || data.getRequest().getRcvrTelNo().isEmpty()) {
            throw new ApiException(ErrorCode.INVALID_INPUT_VALUE, "수령인 연락처는 필수입니다.");
        }

        if (data.getRequest().getDlvyAddr() == null || data.getRequest().getDlvyAddr().isEmpty()) {
            throw new ApiException(ErrorCode.INVALID_INPUT_VALUE, "배송지 주소는 필수입니다.");
        }

        if (data.getRequest().getDlvyZipCd() == null || data.getRequest().getDlvyZipCd().isEmpty()) {
            throw new ApiException(ErrorCode.INVALID_INPUT_VALUE, "배송지 우편번호는 필수입니다.");
        }

        log.debug("배송지 정보 검증 완료");
    }

    /**
     * 주문 금액 검증 (결제 승인 전, DB 데이터 기준)
     * PRD 요구사항: DB에서 실제 저장된 데이터를 조회하여 검증
     */
    public void validatePaymentAmount(OrderProcessingData data) {
        log.debug("주문-결제 금액 검증 (1차, DB 데이터 기준): ordNo={}", data.getOrdNo());

        // DB에서 주문 총 금액 조회 (상품금액 - 할인금액 + 배송비)
        BigDecimal orderTotalAmtFromDB = orderRepository.selectOrderTotalAmount(data.getOrdNo());

        // DB에서 결제 총 금액 조회 (결제대기 상태 포함)
        BigDecimal paymentTotalAmtFromDB = orderRepository.selectPaymentTotalAmountIncludingWait(data.getOrdNo());

        log.info("[금액 검증 1차] DB 기준 - 주문금액: {}, 결제금액: {}",
            orderTotalAmtFromDB, paymentTotalAmtFromDB);

        if (orderTotalAmtFromDB.compareTo(paymentTotalAmtFromDB) != 0) {
            throw new ApiException(ErrorCode.INVALID_INPUT_VALUE,
                String.format("주문 금액과 결제 금액이 일치하지 않습니다. (DB 기준 - 주문:%s, 결제:%s)",
                    orderTotalAmtFromDB, paymentTotalAmtFromDB));
        }

        log.debug("주문-결제 금액 검증 (1차, DB 데이터 기준) 완료");
    }

    /**
     * 주문 금액 검증 (결제 승인 후, DB 데이터 기준)
     * PRD 요구사항: DB에서 실제 저장된 데이터를 조회하여 검증
     */
    public void validatePaymentAmountAfterApproval(OrderProcessingData data) {
        log.debug("주문-결제 금액 검증 (2차, DB 데이터 기준): ordNo={}", data.getOrdNo());

        // DB에서 주문 총 금액 조회 (상품금액 - 할인금액 + 배송비)
        BigDecimal orderTotalAmtFromDB = orderRepository.selectOrderTotalAmount(data.getOrdNo());

        // DB에서 결제 총 금액 조회 (결제완료 상태만)
        BigDecimal paymentTotalAmtFromDB = orderRepository.selectPaymentTotalAmount(data.getOrdNo());

        log.info("[금액 검증 2차] DB 기준 - 주문금액: {}, 결제금액: {}",
            orderTotalAmtFromDB, paymentTotalAmtFromDB);

        if (orderTotalAmtFromDB.compareTo(paymentTotalAmtFromDB) != 0) {
            throw new ApiException(ErrorCode.INVALID_INPUT_VALUE,
                String.format("승인 후 주문 금액과 결제 금액이 일치하지 않습니다. (DB 기준 - 주문:%s, 결제:%s)",
                    orderTotalAmtFromDB, paymentTotalAmtFromDB));
        }

        log.debug("주문-결제 금액 검증 (2차, DB 데이터 기준) 완료");
    }
}
