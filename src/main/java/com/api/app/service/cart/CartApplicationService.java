package com.api.app.service.cart;

import com.api.app.domain.cart.CartDomainService;
import com.api.app.dto.request.cart.CartAddRequest;
import com.api.app.dto.request.cart.CartUpdateRequest;
import com.api.app.dto.response.cart.CartResponse;
import com.api.app.repository.cart.CartRepository;
import com.api.app.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * 장바구니 Application Service
 * 비즈니스 프로세스의 오케스트레이션만 담당합니다.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class CartApplicationService {

    private final CartDomainService cartDomainService;
    private final CartRepository cartRepository;

    /**
     * 장바구니 담기
     * PRD 2.3.1 장바구니 담기 요구사항
     */
    @Transactional
    public Long addToCart(CartAddRequest request) {
        Long mbrNo = SecurityUtil.getCurrentMemberNo();
        log.info("장바구니 담기 시작: mbrNo={}, prodNo={}, qty={}", mbrNo, request.getProdNo(), request.getQty());

        // 1. 유효성 검증
        cartDomainService.validateAddToCart(request.getProdNo(), request.getQty());

        // 2. 장바구니 담기 또는 수량 업데이트
        Long cartNo = cartDomainService.addOrUpdateCart(mbrNo, request.getProdNo(), request.getQty());

        log.info("장바구니 담기 완료: cartNo={}", cartNo);
        return cartNo;
    }

    /**
     * 장바구니 목록 조회
     * PRD 2.3.2 장바구니 조회 요구사항
     */
    public CartResponse getCartList() {
        Long mbrNo = SecurityUtil.getCurrentMemberNo();
        log.info("장바구니 목록 조회 시작: mbrNo={}", mbrNo);

        // 1. 장바구니 목록 조회
        List<CartResponse.CartItem> cartItems = cartRepository.selectCartList(mbrNo);

        // 2. 결제 예정 금액 계산
        BigDecimal productAmt = BigDecimal.ZERO;
        BigDecimal discountAmt = BigDecimal.ZERO;
        BigDecimal deliveryFee = BigDecimal.ZERO;

        for (CartResponse.CartItem item : cartItems) {
            BigDecimal itemPrice = item.getDcPrc() != null ? item.getDcPrc() : item.getSalePrc();
            BigDecimal itemTotal = itemPrice.multiply(BigDecimal.valueOf(item.getQty()));

            productAmt = productAmt.add(item.getSalePrc().multiply(BigDecimal.valueOf(item.getQty())));

            if (item.getDcPrc() != null) {
                BigDecimal discount = item.getSalePrc().subtract(item.getDcPrc()).multiply(BigDecimal.valueOf(item.getQty()));
                discountAmt = discountAmt.add(discount);
            }

            if (item.getDlvyFee() != null) {
                deliveryFee = deliveryFee.add(item.getDlvyFee());
            }
        }

        BigDecimal totalAmt = productAmt.subtract(discountAmt).add(deliveryFee);

        CartResponse.PaymentSummary paymentSummary = CartResponse.PaymentSummary.builder()
            .productAmt(productAmt)
            .discountAmt(discountAmt)
            .deliveryFee(deliveryFee)
            .totalAmt(totalAmt)
            .totalCnt(cartItems.size())
            .build();

        CartResponse response = CartResponse.builder()
            .cartItems(cartItems)
            .paymentSummary(paymentSummary)
            .build();

        log.info("장바구니 목록 조회 완료: count={}", cartItems.size());
        return response;
    }

    /**
     * 장바구니 수량 수정
     */
    @Transactional
    public void updateCartQty(Long cartNo, CartUpdateRequest request) {
        Long mbrNo = SecurityUtil.getCurrentMemberNo();
        log.info("장바구니 수량 수정 시작: cartNo={}, qty={}", cartNo, request.getQty());

        int updated = cartRepository.updateCartQty(cartNo, request.getQty(), mbrNo);
        if (updated == 0) {
            throw new com.api.app.common.exception.ApiException(
                com.api.app.common.exception.ErrorCode.CART_NOT_FOUND,
                "장바구니를 찾을 수 없습니다."
            );
        }

        log.info("장바구니 수량 수정 완료: cartNo={}", cartNo);
    }

    /**
     * 장바구니 삭제
     */
    @Transactional
    public void deleteCart(Long cartNo) {
        Long mbrNo = SecurityUtil.getCurrentMemberNo();
        log.info("장바구니 삭제 시작: cartNo={}", cartNo);

        int deleted = cartRepository.deleteCart(cartNo, mbrNo);
        if (deleted == 0) {
            throw new com.api.app.common.exception.ApiException(
                com.api.app.common.exception.ErrorCode.CART_NOT_FOUND,
                "장바구니를 찾을 수 없습니다."
            );
        }

        log.info("장바구니 삭제 완료: cartNo={}", cartNo);
    }
}
