package com.eclat.petal.member.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    private String accessToken;
    private String refreshToken;
    private MemberInfo member;

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MemberInfo {
        private Long mbrNo;
        private String mbrId;
        private String mbrNm;
        private String birthDt;
        private String addrZip;
        private String addrBase;
        private String addrDtl;
        private String mbrStatCd;
    }

    public static LoginResponse of(String accessToken, String refreshToken, MemberInfo member) {
        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .member(member)
                .build();
    }
}
