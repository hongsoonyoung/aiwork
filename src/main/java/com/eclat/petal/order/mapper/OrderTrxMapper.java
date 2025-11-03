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

    /**
     * 클레임번호 생성 (YYYYMMDD + 0 + 시퀀스 6자리)
     * @return 클레임번호
     */
    String generateClaimNo();

    /**
     * 주문 상세 상태 업데이트
     * @param ordNo 주문번호
     * @param ordDtlSeq 주문상세순번
     * @param ordDtlStatCd 주문상세상태코드
     * @return 수정 건수
     */
    int updateOrderDetailStatus(@Param("ordNo") String ordNo,
                                  @Param("ordDtlSeq") Integer ordDtlSeq,
                                  @Param("ordDtlStatCd") String ordDtlStatCd);

    /**
     * 최대 주문상세순번 조회
     * @param ordNo 주문번호
     * @return 최대 순번
     */
    Integer selectMaxOrdDtlSeq(@Param("ordNo") String ordNo);

    /**
     * 회원 적립금 환불 처리
     * @param mbrNo 회원번호
     * @param refundAmt 환불 적립금
     * @return 수정 건수
     */
    int updateMemberPointRefund(@Param("mbrNo") Long mbrNo, @Param("refundAmt") BigDecimal refundAmt);

    /**
     * 상품 재고 증가 (반품/취소)
     * @param prodNo 상품번호
     * @param qty 증가 수량
     * @return 수정 건수
     */
    int increaseProductStock(@Param("prodNo") Long prodNo, @Param("qty") int qty);

    /**
     * 특정 원주문 상세의 클레임 수량 합계 조회
     * @param ordNo 주문번호
     * @param ordDtlSeq 원주문상세순번
     * @return 클레임 수량 합계 (절댓값)
     */
    Integer selectClaimedQtySum(@Param("ordNo") String ordNo, @Param("ordDtlSeq") Integer ordDtlSeq);

    /**
     * 주문 상세 취소수량 업데이트
     * @param ordNo 주문번호
     * @param ordDtlSeq 주문상세순번
     * @param cnclQty 취소수량 (증가값)
     * @return 수정 건수
     */
    int updateOrderDetailCnclQty(@Param("ordNo") String ordNo,
                                   @Param("ordDtlSeq") Integer ordDtlSeq,
                                   @Param("cnclQty") Integer cnclQty);

    /**
     * 주문 상세 반품수량 업데이트
     * @param ordNo 주문번호
     * @param ordDtlSeq 주문상세순번
     * @param rtnQty 반품수량 (증가값)
     * @return 수정 건수
     */
    int updateOrderDetailRtnQty(@Param("ordNo") String ordNo,
                                  @Param("ordDtlSeq") Integer ordDtlSeq,
                                  @Param("rtnQty") Integer rtnQty);
}
