package com.eclat.petal.order.mapper;

import com.eclat.petal.order.dto.OrderDetailResponse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 주문 조회 Mapper
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@Mapper
public interface OrderMapper {

    /**
     * 주문 상세 조회 (기본정보 + 배송정보)
     * @param ordNo 주문번호
     * @param mbrNo 회원번호
     * @return 주문 상세 정보
     */
    OrderDetailResponse selectOrderDetail(@Param("ordNo") String ordNo, @Param("mbrNo") Long mbrNo);

    /**
     * 주문 상품 목록 조회
     * @param ordNo 주문번호
     * @return 주문 상품 목록
     */
    java.util.List<OrderDetailResponse.OrderProductInfo> selectOrderProducts(@Param("ordNo") String ordNo);

    /**
     * 주문 결제 정보 조회
     * @param ordNo 주문번호
     * @return 결제 정보
     */
    OrderDetailResponse.PaymentInfo selectOrderPayment(@Param("ordNo") String ordNo);

    /**
     * 주문 목록 조회
     * @param mbrNo 회원번호
     * @return 주문 목록
     */
    java.util.List<java.util.Map<String, Object>> selectOrderList(@Param("mbrNo") Long mbrNo);

    /**
     * 주문 상세 항목 조회 (클레임용)
     * @param ordNo 주문번호
     * @param ordGoodsSeq 주문상품순번
     * @param ordProcSeq 주문처리순번
     * @param mbrNo 회원번호
     * @return 주문 상세 항목
     */
    java.util.Map<String, Object> selectOrderDetailItem(@Param("ordNo") String ordNo,
                                                          @Param("ordGoodsSeq") String ordGoodsSeq,
                                                          @Param("ordProcSeq") String ordProcSeq,
                                                          @Param("mbrNo") Long mbrNo);

    /**
     * 주문 결제 정보 목록 조회 (복수)
     * @param ordNo 주문번호
     * @return 결제 정보 목록
     */
    java.util.List<java.util.Map<String, Object>> selectOrderPayments(@Param("ordNo") String ordNo);
}
