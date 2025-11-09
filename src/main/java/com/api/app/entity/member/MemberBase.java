package com.api.app.entity.member;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 회원 기본 Entity (ET_MBR_BASE)
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberBase {

    private Long mbrNo;                // 회원번호 (PK, Sequence)
    private String mbrId;              // 회원아이디 (이메일 형식)
    private String mbrPwd;             // 비밀번호 (암호화)
    private String mbrNm;              // 회원명
    private String birthDt;            // 생년월일 (YYYYMMDD)
    private String mbrStatCd;          // 회원상태코드 (001:활성, 002:휴면, 003:탈퇴)
    private Integer loginFailCnt;      // 로그인실패횟수
    private String useYn;              // 사용여부 (Y/N)

    // 시스템 컬럼
    private String sysRegId;           // 등록자
    private LocalDateTime sysRegDtm;   // 등록일시
    private String sysModId;           // 수정자
    private LocalDateTime sysModDtm;   // 수정일시

    /**
     * 계정 잠금 여부 확인
     */
    public boolean isLocked() {
        return loginFailCnt != null && loginFailCnt >= 5;
    }

    /**
     * 활성 회원 여부
     */
    public boolean isActive() {
        return "001".equals(mbrStatCd) && "Y".equals(useYn);
    }
}
