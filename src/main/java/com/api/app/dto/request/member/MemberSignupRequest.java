package com.api.app.dto.request.member;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 회원가입 요청 DTO
 * PRD 2.1.1 회원가입 요구사항
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "회원가입 요청")
public class MemberSignupRequest {

    @NotBlank(message = "아이디는 필수입니다")
    @Email(message = "이메일 형식이 올바르지 않습니다")
    @Schema(description = "아이디 (이메일 형식)", example = "test@naver.com", required = true)
    private String mbrId;

    @NotBlank(message = "비밀번호는 필수입니다")
    @Pattern(
        regexp = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,15}$",
        message = "비밀번호는 8~15자 영문, 숫자, 특수문자를 포함해야 합니다"
    )
    @Schema(description = "비밀번호 (8~15자 영문+숫자+특수문자)", example = "test1234!", required = true)
    private String mbrPwd;

    @NotBlank(message = "비밀번호 확인은 필수입니다")
    @Schema(description = "비밀번호 확인", example = "test1234!", required = true)
    private String mbrPwdConfirm;

    @NotBlank(message = "이름은 필수입니다")
    @Size(min = 2, max = 50, message = "이름은 2~50자 이내로 입력해주세요")
    @Schema(description = "이름", example = "홍길동", required = true)
    private String mbrNm;

    @NotBlank(message = "우편번호는 필수입니다")
    @Schema(description = "우편번호", example = "06234", required = true)
    private String addrZip;

    @NotBlank(message = "기본주소는 필수입니다")
    @Schema(description = "기본주소", example = "서울시 강남구 테헤란로 123", required = true)
    private String addrBase;

    @Schema(description = "상세주소", example = "101동 101호")
    private String addrDtl;

    @Pattern(regexp = "^\\d{8}$", message = "생년월일은 8자리 숫자로 입력해주세요")
    @Schema(description = "생년월일 (YYYYMMDD)", example = "19900101")
    private String birthDt;
}
