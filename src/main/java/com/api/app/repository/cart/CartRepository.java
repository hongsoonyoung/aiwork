package com.api.app.repository.cart;

import com.api.app.dto.processing.order.OrderProcessingData;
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
}
