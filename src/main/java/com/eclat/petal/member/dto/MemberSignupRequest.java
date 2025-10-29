package com.eclat.petal.member.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberSignupRequest {

    @NotBlank(message = "아이디는 필수입니다.")
    @Size(min = 4, max = 20, message = "아이디는 4~20자 이내로 입력해주세요.")
    private String mbrId;

    @NotBlank(message = "비밀번호는 필수입니다.")
    @Pattern(
        regexp = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,15}$",
        message = "비밀번호는 8~15자 영문, 숫자, 특수문자를 포함해야 합니다."
    )
    private String mbrPwd;

    @NotBlank(message = "이름은 필수입니다.")
    @Size(min = 2, max = 50, message = "이름은 2~50자 이내로 입력해주세요.")
    private String mbrNm;

    @Pattern(regexp = "^\\d{8}$", message = "생년월일은 8자리 숫자로 입력해주세요.")
    private String birthDt;

    @Size(max = 10, message = "우편번호는 10자 이내로 입력해주세요.")
    private String addrZip;

    @Size(max = 200, message = "기본주소는 200자 이내로 입력해주세요.")
    private String addrBase;

    @Size(max = 200, message = "상세주소는 200자 이내로 입력해주세요.")
    private String addrDtl;
}
