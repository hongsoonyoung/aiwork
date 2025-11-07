package com.api.app.repository.member;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

/**
 * 회원 Repository (MyBatis Mapper)
 */
@Mapper
public interface MemberRepository {

    /**
     * 회원 적립금 조회
     */
    BigDecimal selectMemberPoint(@Param("mbrNo") Long mbrNo);

    /**
     * 적립금 사용 처리
     */
    int updateMemberPointUse(@Param("mbrNo") Long mbrNo, @Param("useAmt") BigDecimal useAmt);

    /**
     * 적립금 환불 처리
     */
    int updateMemberPointRefund(@Param("mbrNo") Long mbrNo, @Param("refundAmt") BigDecimal refundAmt);

    /**
     * 적립금 이력 등록
     */
    int insertPointHistory(
        @Param("mbrNo") Long mbrNo,
        @Param("pointAmt") BigDecimal pointAmt,
        @Param("pointRsn") String pointRsn,
        @Param("ordNo") String ordNo,
        @Param("regId") String regId
    );
}
