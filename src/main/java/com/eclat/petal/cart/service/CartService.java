package com.eclat.petal.cart.service;

import com.eclat.petal.cart.dto.CartAddRequest;
import com.eclat.petal.cart.dto.CartResponse;
import com.eclat.petal.cart.dto.CartUpdateRequest;

import java.util.List;

/**
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
public interface CartService {

    /**
     * 장바구니 담기
     * @param mbrNo 회원번호
     * @param request 장바구니 담기 요청
     * @return 장바구니번호
     */
    Long addCart(Long mbrNo, CartAddRequest request);

    /**
     * 장바구니 목록 조회
     * @param mbrNo 회원번호
     * @return 장바구니 목록
     */
    List<CartResponse> getCartList(Long mbrNo);

    /**
     * 장바구니 수량 변경
     * @param mbrNo 회원번호
     * @param request 수량 변경 요청
     */
    void updateCartQty(Long mbrNo, CartUpdateRequest request);

    /**
     * 장바구니 삭제
     * @param mbrNo 회원번호
     * @param cartNo 장바구니번호
     */
    void deleteCart(Long mbrNo, Long cartNo);

    /**
     * 장바구니 여러 건 삭제
     * @param mbrNo 회원번호
     * @param cartNos 장바구니번호 목록
     */
    void deleteCartList(Long mbrNo, List<Long> cartNos);
}
