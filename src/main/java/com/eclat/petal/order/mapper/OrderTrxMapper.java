package com.eclat.petal.order.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 주문 등록/수정/삭제 Mapper
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@Mapper
public interface OrderTrxMapper {

    /**
     * 주문번호 생성 (YYYYMMDD + O + 시퀀스 6자리)
     * @return 주문번호
     */
    String generateOrderNo();

    /**
     * 주문 기본 정보 등록
     * @param params 주문 정보
     * @return 등록 건수
     */
    int insertOrderBase(Map<String, Object> params);

    /**
     * 주문 상세 정보 등록
     * @param params 주문 상세 정보
     * @return 등록 건수
     */
    int insertOrderDetail(Map<String, Object> params);

    /**
     * 주문 배송지 정보 등록
     * @param params 배송지 정보
     * @return 등록 건수
     */
    int insertOrderDelivery(Map<String, Object> params);

    /**
     * 장바구니 주문 완료 처리 (ORD_YN = 'Y')
     * @param cartNo 장바구니번호
     * @return 수정 건수
     */
    int updateCartOrdered(@Param("cartNo") Long cartNo);

    /**
     * 회원 적립금 사용 처리
     * @param mbrNo 회원번호
     * @param usePointAmt 사용 적립금
     * @return 수정 건수
     */
    int updateMemberPointUse(@Param("mbrNo") Long mbrNo, @Param("usePointAmt") BigDecimal usePointAmt);

    /**
     * 회원 적립금 사용 이력 등록
     * @param params 적립금 이력 정보
     * @return 등록 건수
     */
    int insertMemberPointHistory(Map<String, Object> params);

    /**
     * 상품 재고 차감
     * @param prodNo 상품번호
     * @param qty 차감 수량
     * @return 수정 건수
     */
    int decreaseProductStock(@Param("prodNo") Long prodNo, @Param("qty") int qty);
}
