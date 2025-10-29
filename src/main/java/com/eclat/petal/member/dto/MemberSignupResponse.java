package com.eclat.petal.member.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberSignupResponse {

    private Long mbrNo;
    private String mbrId;
    private String mbrNm;
    private String mbrStatCd;

    public static MemberSignupResponse of(Long mbrNo, String mbrId, String mbrNm, String mbrStatCd) {
        return MemberSignupResponse.builder()
                .mbrNo(mbrNo)
                .mbrId(mbrId)
                .mbrNm(mbrNm)
                .mbrStatCd(mbrStatCd)
                .build();
    }
}
