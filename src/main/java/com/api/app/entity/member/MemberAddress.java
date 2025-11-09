package com.api.app.entity.member;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 회원 주소 Entity (ET_MBR_ADDR)
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberAddress {

    private Long mbrAddrSeq;           // 회원주소순번 (PK, Sequence)
    private Long mbrNo;                // 회원번호 (FK)
    private String addrZip;            // 우편번호
    private String addrBase;           // 기본주소
    private String addrDtl;            // 상세주소
    private String dfltAddrYn;         // 기본주소여부 (Y/N)
    private String useYn;              // 사용여부 (Y/N)

    // 시스템 컬럼
    private String sysRegId;           // 등록자
    private LocalDateTime sysRegDtm;   // 등록일시
    private String sysModId;           // 수정자
    private LocalDateTime sysModDtm;   // 수정일시
}
