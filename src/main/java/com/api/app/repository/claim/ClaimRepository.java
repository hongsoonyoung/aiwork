package com.api.app.repository.claim;

import com.api.app.dto.response.claim.OrderDetailResponse;
import com.api.app.dto.response.claim.OrderListResponse;
import com.api.app.entity.order.OrderDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 클레임 Repository (MyBatis Mapper)
 * 주문상세 조회, 주문취소 관련 쿼리
 */
@Mapper
public interface ClaimRepository {

    /**
     * 주문 목록 조회
     */
    List<OrderListResponse> selectOrderList(@Param("mbrNo") Long mbrNo);

    /**
     * 주문 기본 정보 조회 (상세용)
     */
    OrderDetailResponse.OrderInfo selectOrderInfo(@Param("ordNo") String ordNo, @Param("mbrNo") Long mbrNo);

    /**
     * 주문 상품 목록 조회 (상세용)
     */
    List<OrderDetailResponse.ProductInfo> selectOrderProducts(@Param("ordNo") String ordNo);

    /**
     * 주문 배송지 정보 조회 (상세용)
     */
    OrderDetailResponse.DeliveryInfo selectOrderDelivery(@Param("ordNo") String ordNo);

    /**
     * 주문 결제 정보 조회 (상세용)
     */
    OrderDetailResponse.PaymentInfo selectOrderPaymentInfo(@Param("ordNo") String ordNo);

    /**
     * 결제 수단별 목록 조회 (상세용)
     */
    List<OrderDetailResponse.PaymentMethodInfo> selectPaymentMethods(@Param("ordNo") String ordNo);

    /**
     * 클레임번호 생성
     */
    String generateClaimNo();

    /**
     * 주문 상세 조회 (취소용 - 수량 확인)
     */
    OrderDetail selectOrderDetailForCancel(@Param("ordNo") String ordNo, @Param("ordGoodsSeq") String ordGoodsSeq, @Param("ordProcSeq") String ordProcSeq);

    /**
     * 주문 상세 업데이트 (취소수량 업데이트)
     */
    int updateOrderDetailCancelQty(@Param("ordNo") String ordNo,
                                    @Param("ordGoodsSeq") String ordGoodsSeq,
                                    @Param("ordProcSeq") String ordProcSeq,
                                    @Param("cancelQty") Integer cancelQty,
                                    @Param("mbrNo") Long mbrNo);

    /**
     * 클레임 주문 상세 생성
     */
    int insertClaimOrderDetail(OrderDetail orderDetail);

    /**
     * 주문 상세 목록 조회 (원주문 - ord_proc_seq = 1)
     */
    List<OrderDetail> selectOriginalOrderDetails(@Param("ordNo") String ordNo);

    /**
     * 최대 주문상세순번 조회
     */
    Integer selectMaxOrdDtlSeq(@Param("ordNo") String ordNo);

    /**
     * 최대 주문처리순번 조회 (특정 ord_goods_seq)
     */
    Integer selectMaxOrdProcSeq(@Param("ordNo") String ordNo, @Param("ordGoodsSeq") String ordGoodsSeq);
}
