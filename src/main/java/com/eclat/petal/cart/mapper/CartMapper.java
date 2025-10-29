package com.eclat.petal.cart.mapper;

import com.eclat.petal.cart.dto.CartResponse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@Mapper
public interface CartMapper {

    /**
     * 장바구니 목록 조회 (회원번호로 조회)
     * @param mbrNo 회원번호
     * @return 장바구니 목록
     */
    List<CartResponse> selectCartList(@Param("mbrNo") Long mbrNo);

    /**
     * 장바구니 단건 조회
     * @param cartNo 장바구니번호
     * @return 장바구니 정보
     */
    CartResponse selectCartByCartNo(@Param("cartNo") Long cartNo);

    /**
     * 장바구니 상품 존재 여부 확인
     * @param mbrNo 회원번호
     * @param prodNo 상품번호
     * @return 장바구니 정보 (없으면 null)
     */
    CartResponse selectCartByMbrAndProd(@Param("mbrNo") Long mbrNo, @Param("prodNo") Long prodNo);
}
