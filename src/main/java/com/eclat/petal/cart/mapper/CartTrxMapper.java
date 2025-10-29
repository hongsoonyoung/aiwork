package com.eclat.petal.cart.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@Mapper
public interface CartTrxMapper {

    /**
     * 장바구니 담기 (신규)
     * @param mbrNo 회원번호
     * @param prodNo 상품번호
     * @param cartQty 수량
     * @param regId 등록자ID
     * @return 등록 건수
     */
    int insertCart(@Param("mbrNo") Long mbrNo,
                   @Param("prodNo") Long prodNo,
                   @Param("cartQty") Integer cartQty,
                   @Param("regId") String regId);

    /**
     * 장바구니 수량 업데이트 (기존 상품)
     * @param cartNo 장바구니번호
     * @param cartQty 수량
     * @param updId 수정자ID
     * @return 수정 건수
     */
    int updateCartQty(@Param("cartNo") Long cartNo,
                      @Param("cartQty") Integer cartQty,
                      @Param("updId") String updId);

    /**
     * 장바구니 수량 증가 (기존 상품에 추가)
     * @param cartNo 장바구니번호
     * @param cartQty 증가할 수량
     * @param updId 수정자ID
     * @return 수정 건수
     */
    int increaseCartQty(@Param("cartNo") Long cartNo,
                        @Param("cartQty") Integer cartQty,
                        @Param("updId") String updId);

    /**
     * 장바구니 삭제 (USE_YN='N' 처리)
     * @param cartNo 장바구니번호
     * @param updId 수정자ID
     * @return 수정 건수
     */
    int deleteCart(@Param("cartNo") Long cartNo,
                   @Param("updId") String updId);

    /**
     * 장바구니 여러 건 삭제
     * @param cartNos 장바구니번호 목록
     * @param updId 수정자ID
     * @return 수정 건수
     */
    int deleteCartList(@Param("cartNos") List<Long> cartNos,
                       @Param("updId") String updId);
}
