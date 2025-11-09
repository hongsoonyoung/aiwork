package com.api.app.dto.response.member;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 회원가입 응답 DTO
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "회원가입 응답")
public class MemberSignupResponse {

    @Schema(description = "회원번호", example = "1")
    private Long mbrNo;

    @Schema(description = "회원아이디", example = "test@naver.com")
    private String mbrId;

    @Schema(description = "회원명", example = "홍길동")
    private String mbrNm;

    @Schema(description = "메시지", example = "회원가입이 완료되었습니다")
    private String message;
}
