package com.api.app.repository.cart;

import com.api.app.dto.processing.order.OrderProcessingData;
import com.api.app.dto.response.cart.CartResponse;
import com.api.app.entity.cart.CartBase;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 장바구니 Repository (MyBatis Mapper)
 */
@Mapper
public interface CartRepository {

    /**
     * 주문용 장바구니 상품 조회
     */
    List<OrderProcessingData.OrderItemValidation> selectCartItemsForOrder(
        @Param("mbrNo") Long mbrNo,
        @Param("cartNos") List<Long> cartNos
    );

    /**
     * 장바구니 주문 완료 처리
     */
    int updateCartOrdered(@Param("cartNo") Long cartNo);

    /**
     * 상품번호로 장바구니 조회 (중복 체크용)
     */
    CartBase selectCartByProdNo(
        @Param("mbrNo") Long mbrNo,
        @Param("prodNo") Long prodNo
    );

    /**
     * 장바구니 등록
     */
    int insertCart(CartBase cart);

    /**
     * 장바구니 수량 수정
     */
    int updateCartQty(
        @Param("cartNo") Long cartNo,
        @Param("qty") Integer qty,
        @Param("mbrNo") Long mbrNo
    );

    /**
     * 장바구니 목록 조회
     */
    List<CartResponse.CartItem> selectCartList(@Param("mbrNo") Long mbrNo);

    /**
     * 장바구니 삭제 (soft delete)
     */
    int deleteCart(
        @Param("cartNo") Long cartNo,
        @Param("mbrNo") Long mbrNo
    );
}
