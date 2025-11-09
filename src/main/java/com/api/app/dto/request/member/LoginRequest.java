package com.api.app.dto.request.member;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 로그인 요청 DTO
 * PRD 2.1.2 로그인 요구사항
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "로그인 요청")
public class LoginRequest {

    @NotBlank(message = "아이디를 입력해주세요")
    @Schema(description = "아이디 (이메일)", example = "test@naver.com", required = true)
    private String mbrId;

    @NotBlank(message = "비밀번호를 입력해주세요")
    @Schema(description = "비밀번호", example = "test1234!", required = true)
    private String mbrPwd;
}
