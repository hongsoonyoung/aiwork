package com.eclat.petal.cart.service;

import com.eclat.petal.cart.dto.CartAddRequest;
import com.eclat.petal.cart.dto.CartResponse;
import com.eclat.petal.cart.dto.CartUpdateRequest;
import com.eclat.petal.cart.mapper.CartMapper;
import com.eclat.petal.cart.mapper.CartTrxMapper;
import com.eclat.petal.common.exception.ApiException;
import com.eclat.petal.common.exception.ErrorCode;
import com.eclat.petal.product.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartMapper cartMapper;
    private final CartTrxMapper cartTrxMapper;
    private final ProductMapper productMapper;

    @Override
    @Transactional
    public Long addCart(Long mbrNo, CartAddRequest request) {
        log.debug("장바구니 담기 시작: mbrNo={}, prodNo={}, qty={}", mbrNo, request.getProdNo(), request.getCartQty());

        // 재고 확인
        Integer availableStock = productMapper.selectProductStock(request.getProdNo());
        if (availableStock == null || availableStock < request.getCartQty()) {
            log.warn("재고 부족: prodNo={}, 요청수량={}, 가용재고={}", request.getProdNo(), request.getCartQty(), availableStock);
            throw new ApiException(ErrorCode.OUT_OF_STOCK);
        }

        // 기존에 장바구니에 동일 상품이 있는지 확인
        CartResponse existingCart = cartMapper.selectCartByMbrAndProd(mbrNo, request.getProdNo());

        Long cartNo;

        if (existingCart != null) {
            // 기존 상품이 있으면 수량 증가 전에 재고 재확인
            int totalQty = existingCart.getCartQty() + request.getCartQty();
            if (availableStock < totalQty) {
                log.warn("재고 부족 (기존 장바구니 포함): prodNo={}, 총수량={}, 가용재고={}", request.getProdNo(), totalQty, availableStock);
                throw new ApiException(ErrorCode.OUT_OF_STOCK);
            }

            // 기존 상품이 있으면 수량 증가
            log.debug("기존 장바구니에 상품 존재, 수량 증가: cartNo={}", existingCart.getCartNo());
            int updated = cartTrxMapper.increaseCartQty(
                    existingCart.getCartNo(),
                    request.getCartQty(),
                    String.valueOf(mbrNo)
            );

            if (updated == 0) {
                throw new ApiException(ErrorCode.CART_UPDATE_FAILED);
            }

            cartNo = existingCart.getCartNo();
        } else {
            // 신규 등록
            log.debug("새로운 상품 장바구니에 담기");
            int inserted = cartTrxMapper.insertCart(
                    mbrNo,
                    request.getProdNo(),
                    request.getCartQty(),
                    String.valueOf(mbrNo)
            );

            if (inserted == 0) {
                throw new ApiException(ErrorCode.CART_ADD_FAILED);
            }

            // 방금 추가한 장바구니 번호 조회
            CartResponse newCart = cartMapper.selectCartByMbrAndProd(mbrNo, request.getProdNo());
            if (newCart == null) {
                throw new ApiException(ErrorCode.CART_ADD_FAILED);
            }
            cartNo = newCart.getCartNo();
        }

        log.info("장바구니 담기 완료: mbrNo={}, prodNo={}, cartNo={}", mbrNo, request.getProdNo(), cartNo);
        return cartNo;
    }

    @Override
    public List<CartResponse> getCartList(Long mbrNo) {
        log.debug("장바구니 목록 조회 시작: mbrNo={}", mbrNo);
        List<CartResponse> cartList = cartMapper.selectCartList(mbrNo);
        log.info("장바구니 목록 조회 완료: mbrNo={}, count={}", mbrNo, cartList.size());
        return cartList;
    }

    @Override
    @Transactional
    public void updateCartQty(Long mbrNo, CartUpdateRequest request) {
        log.debug("장바구니 수량 변경 시작: cartNo={}, qty={}", request.getCartNo(), request.getCartQty());

        // 본인 장바구니인지 확인
        CartResponse cart = cartMapper.selectCartByCartNo(request.getCartNo());
        if (cart == null) {
            throw new ApiException(ErrorCode.DATA_NOT_FOUND);
        }

        if (!cart.getMbrNo().equals(mbrNo)) {
            throw new ApiException(ErrorCode.UNAUTHORIZED);
        }

        // 재고 확인
        Integer availableStock = productMapper.selectProductStock(cart.getProdNo());
        if (availableStock == null || availableStock < request.getCartQty()) {
            log.warn("재고 부족: prodNo={}, 요청수량={}, 가용재고={}", cart.getProdNo(), request.getCartQty(), availableStock);
            throw new ApiException(ErrorCode.OUT_OF_STOCK);
        }

        int updated = cartTrxMapper.updateCartQty(
                request.getCartNo(),
                request.getCartQty(),
                String.valueOf(mbrNo)
        );

        if (updated == 0) {
            throw new ApiException(ErrorCode.CART_UPDATE_FAILED);
        }

        log.info("장바구니 수량 변경 완료: cartNo={}", request.getCartNo());
    }

    @Override
    @Transactional
    public void deleteCart(Long mbrNo, Long cartNo) {
        log.debug("장바구니 삭제 시작: cartNo={}", cartNo);

        // 본인 장바구니인지 확인
        CartResponse cart = cartMapper.selectCartByCartNo(cartNo);
        if (cart == null) {
            throw new ApiException(ErrorCode.DATA_NOT_FOUND);
        }

        if (!cart.getMbrNo().equals(mbrNo)) {
            throw new ApiException(ErrorCode.UNAUTHORIZED);
        }

        int deleted = cartTrxMapper.deleteCart(cartNo, String.valueOf(mbrNo));

        if (deleted == 0) {
            throw new ApiException(ErrorCode.CART_DELETE_FAILED);
        }

        log.info("장바구니 삭제 완료: cartNo={}", cartNo);
    }

    @Override
    @Transactional
    public void deleteCartList(Long mbrNo, List<Long> cartNos) {
        log.debug("장바구니 여러 건 삭제 시작: count={}", cartNos.size());

        if (cartNos == null || cartNos.isEmpty()) {
            throw new ApiException(ErrorCode.INVALID_PARAMETER);
        }

        // 본인 장바구니만 삭제하도록 검증 (선택사항, 성능을 위해 생략 가능)
        int deleted = cartTrxMapper.deleteCartList(cartNos, String.valueOf(mbrNo));

        log.info("장바구니 여러 건 삭제 완료: count={}", deleted);
    }
}
