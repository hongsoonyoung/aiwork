package com.api.app.repository.payment;

import com.api.app.entity.payment.PaymentBase;
import com.api.app.entity.payment.PgTransaction;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 결제 Repository (MyBatis Mapper)
 */
@Mapper
public interface PaymentRepository {

    /**
     * 결제 기본 정보 등록
     * @return 생성된 결제번호
     */
    Long insertPaymentBase(PaymentBase paymentBase);

    /**
     * PG 거래 정보 등록
     */
    int insertPgTransaction(PgTransaction pgTransaction);

    /**
     * 결제 정보 조회
     */
    PaymentBase selectPaymentBase(@Param("payNo") Long payNo);

    /**
     * PG 거래 정보 조회
     */
    PgTransaction selectPgTransaction(@Param("pgTrxId") String pgTrxId);

    /**
     * 환불 가능 금액 업데이트
     */
    int updateRefundableAmount(@Param("payNo") Long payNo, @Param("refundAmt") java.math.BigDecimal refundAmt);

    /**
     * 주문번호로 결제 목록 조회 (환불 가능 금액 포함)
     */
    java.util.List<PaymentBase> selectPaymentsByOrderNo(@Param("ordNo") String ordNo);

    /**
     * 결제 상태 업데이트
     */
    int updatePaymentStatus(@Param("payNo") Long payNo, @Param("payStatCd") String payStatCd, @Param("mbrNo") Long mbrNo);
}
