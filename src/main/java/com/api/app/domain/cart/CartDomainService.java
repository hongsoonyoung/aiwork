package com.api.app.domain.cart;

import com.api.app.common.exception.ApiException;
import com.api.app.common.exception.ErrorCode;
import com.api.app.entity.cart.CartBase;
import com.api.app.repository.cart.CartRepository;
import com.api.app.repository.product.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 장바구니 Domain Service
 * 장바구니 도메인의 핵심 비즈니스 로직을 처리합니다.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class CartDomainService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    /**
     * 장바구니 담기 유효성 검증
     */
    public void validateAddToCart(Long prodNo, Integer qty) {
        log.debug("장바구니 담기 유효성 검증: prodNo={}, qty={}", prodNo, qty);

        // 재고 확인
        Integer stockQty = productRepository.selectProductStock(prodNo);
        if (stockQty == null || stockQty < qty) {
            throw new ApiException(ErrorCode.OUT_OF_STOCK,
                String.format("재고가 부족합니다. (요청: %d, 재고: %d)", qty, stockQty != null ? stockQty : 0));
        }

        log.debug("장바구니 담기 유효성 검증 완료");
    }

    /**
     * 장바구니 담기 또는 수량 업데이트
     */
    public Long addOrUpdateCart(Long mbrNo, Long prodNo, Integer qty) {
        log.debug("장바구니 담기/업데이트: mbrNo={}, prodNo={}, qty={}", mbrNo, prodNo, qty);

        // 1. 기존 장바구니 확인
        CartBase existingCart = cartRepository.selectCartByProdNo(mbrNo, prodNo);

        if (existingCart != null) {
            // 2-1. 기존 장바구니가 있으면 수량 업데이트
            int newQty = existingCart.getQty() + qty;
            cartRepository.updateCartQty(existingCart.getCartNo(), newQty, mbrNo);
            log.debug("장바구니 수량 업데이트: cartNo={}, newQty={}", existingCart.getCartNo(), newQty);
            return existingCart.getCartNo();
        } else {
            // 2-2. 새로운 장바구니 생성
            CartBase newCart = CartBase.builder()
                .mbrNo(mbrNo)
                .prodNo(prodNo)
                .qty(qty)
                .ordYn("N")
                .useYn("Y")
                .sysRegId(String.valueOf(mbrNo))
                .sysModId(String.valueOf(mbrNo))
                .build();

            int inserted = cartRepository.insertCart(newCart);
            if (inserted == 0) {
                throw new ApiException(ErrorCode.INTERNAL_SERVER_ERROR, "장바구니 등록 실패");
            }

            log.debug("장바구니 신규 등록: cartNo={}", newCart.getCartNo());
            return newCart.getCartNo();
        }
    }
}
