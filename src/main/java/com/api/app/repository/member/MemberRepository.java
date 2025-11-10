package com.api.app.repository.member;

import com.api.app.dto.response.member.DefaultAddressResponse;
import com.api.app.entity.member.MemberAddress;
import com.api.app.entity.member.MemberBase;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

/**
 * 회원 Repository (MyBatis Mapper)
 */
@Mapper
public interface MemberRepository {

    /**
     * 회원 등록
     */
    int insertMember(MemberBase member);

    /**
     * 회원 주소 등록
     */
    int insertMemberAddress(MemberAddress address);

    /**
     * 아이디 중복 체크
     */
    int selectMemberIdCount(@Param("mbrId") String mbrId);

    /**
     * 아이디로 회원 조회 (로그인용)
     */
    MemberBase selectMemberByMbrId(@Param("mbrId") String mbrId);

    /**
     * 회원번호로 회원 조회
     */
    MemberBase selectMemberByMbrNo(@Param("mbrNo") Long mbrNo);

    /**
     * 로그인 실패 횟수 증가
     */
    int updateLoginFailCnt(@Param("mbrId") String mbrId);

    /**
     * 로그인 실패 횟수 초기화
     */
    int updateLoginFailCntReset(@Param("mbrId") String mbrId);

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

    /**
     * 기본 배송지 조회
     */
    DefaultAddressResponse selectDefaultAddress(@Param("mbrNo") Long mbrNo);
}
