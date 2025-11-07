package com.api.app.repository.order;

import com.api.app.entity.order.OrderBase;
import com.api.app.entity.order.OrderDetail;
import com.api.app.entity.order.OrderDelivery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 주문 Repository (MyBatis Mapper)
 */
@Mapper
public interface OrderRepository {

    /**
     * 주문번호 생성
     */
    String generateOrderNo();

    /**
     * 주문 기본 정보 등록
     */
    int insertOrderBase(OrderBase orderBase);

    /**
     * 주문 상세 정보 등록
     */
    int insertOrderDetail(OrderDetail orderDetail);

    /**
     * 주문 배송지 정보 등록
     */
    int insertOrderDelivery(OrderDelivery orderDelivery);

    /**
     * 주문 기본 정보 조회
     */
    OrderBase selectOrderBase(@Param("ordNo") String ordNo);

    /**
     * 주문 상세 정보 조회
     */
    OrderDetail selectOrderDetail(@Param("ordNo") String ordNo, @Param("ordGoodsSeq") String ordGoodsSeq);

    /**
     * 장바구니 주문 완료 처리
     */
    int updateCartOrdered(@Param("cartNo") Long cartNo);

    /**
     * 주문 총 금액 조회 (DB 데이터 기준)
     */
    java.math.BigDecimal selectOrderTotalAmount(@Param("ordNo") String ordNo);

    /**
     * 결제 총 금액 조회 - 결제완료만 (DB 데이터 기준)
     */
    java.math.BigDecimal selectPaymentTotalAmount(@Param("ordNo") String ordNo);

    /**
     * 결제 총 금액 조회 - 결제대기 포함 (DB 데이터 기준)
     */
    java.math.BigDecimal selectPaymentTotalAmountIncludingWait(@Param("ordNo") String ordNo);
}
