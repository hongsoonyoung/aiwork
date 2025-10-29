package com.eclat.petal.member.mapper;

import com.eclat.petal.member.dto.MemberSignupRequest;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

@Mapper
public interface MemberMapper {

    /**
     * 회원 ID 중복 체크
     * @param mbrId 회원 아이디
     * @return 존재 여부 (1: 존재, 0: 미존재)
     */
    int existsByMbrId(@Param("mbrId") String mbrId);

    /**
     * 회원 번호 생성 (시퀀스 사용)
     * @return 새로운 회원 번호
     */
    Long generateMbrNo();

    /**
     * 회원 가입 (ET_MBR_BASE INSERT)
     * @param params 회원 가입 정보 (mbrNo, mbrId, encodedPwd, mbrNm, birthDt, mbrStatCd)
     * @return 삽입된 행 수
     */
    int insertMember(Map<String, Object> params);

    /**
     * 회원 배송지 등록 (ET_MBR_ADDR INSERT) - 기본 배송지
     * @param params 배송지 정보 (mbrNo, addrSeq, addrZip, addrBase, addrDtl, dfltAddrYn)
     * @return 삽입된 행 수
     */
    int insertMemberAddress(Map<String, Object> params);

    /**
     * 회원 적립금 합계 초기화 (ET_MBR_POINT_SUM INSERT)
     * @param mbrNo 회원 번호
     * @return 삽입된 행 수
     */
    int insertMemberPointSum(@Param("mbrNo") Long mbrNo);

    /**
     * 회원 상태 이력 등록 (ET_MBR_STAT_HST INSERT) - 최초 가입
     * @param params 상태 이력 정보 (mbrNo, mbrStatCd, statStDtm, statEndDtm)
     * @return 삽입된 행 수
     */
    int insertMemberStatusHistory(Map<String, Object> params);

    /**
     * 회원 정보 조회 (ID로)
     * @param mbrId 회원 아이디
     * @return 회원 정보
     */
    Map<String, Object> findByMbrId(@Param("mbrId") String mbrId);

    /**
     * 회원 정보 조회 (번호로)
     * @param mbrNo 회원 번호
     * @return 회원 정보
     */
    Map<String, Object> findByMbrNo(@Param("mbrNo") Long mbrNo);

    /**
     * 회원 적립금 조회
     * @param mbrNo 회원 번호
     * @return 적립금 정보 (AVAIL_POINT_AMT)
     */
    Map<String, Object> selectMemberPoint(@Param("mbrNo") Long mbrNo);

    /**
     * 회원 기본 배송지 조회
     * @param mbrNo 회원 번호
     * @return 배송지 정보
     */
    Map<String, Object> selectDefaultAddress(@Param("mbrNo") Long mbrNo);
}
