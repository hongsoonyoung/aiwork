package com.api.app.controller.member;

import com.api.app.common.dto.ApiResponse;
import com.api.app.dto.request.member.LoginRequest;
import com.api.app.dto.request.member.MemberSignupRequest;
import com.api.app.dto.response.member.DefaultAddressResponse;
import com.api.app.dto.response.member.LoginResponse;
import com.api.app.dto.response.member.MemberSignupResponse;
import com.api.app.service.member.MemberApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 회원 Controller
 * API 요청/응답 처리 및 검증만 담당합니다.
 */
@RestController
@RequestMapping("/api/member")
@Slf4j
@RequiredArgsConstructor
@Tag(name = "회원 관리", description = "회원가입, 로그인 및 배송지 관리 API")
public class MemberController {

    private final MemberApplicationService memberApplicationService;

    @Operation(summary = "회원가입", description = "신규 회원을 등록합니다 (PRD 2.1.1)")
    @PostMapping("/signup")
    public ApiResponse<MemberSignupResponse> signup(
            @Validated @RequestBody MemberSignupRequest request
    ) {
        log.info("회원가입 API 호출: mbrId={}", request.getMbrId());
        MemberSignupResponse response = memberApplicationService.signup(request);
        return ApiResponse.success(response);
    }

    @Operation(summary = "로그인", description = "아이디와 비밀번호로 로그인합니다 (PRD 2.1.2)")
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(
            @Validated @RequestBody LoginRequest request
    ) {
        log.info("로그인 API 호출: mbrId={}", request.getMbrId());
        LoginResponse response = memberApplicationService.login(request);
        return ApiResponse.success(response);
    }

    @Operation(summary = "기본 배송지 조회", description = "회원의 기본 배송지 정보를 조회합니다")
    @GetMapping("/addresses/default")
    public ApiResponse<DefaultAddressResponse> getDefaultAddress() {
        log.info("기본 배송지 조회 API 호출");
        DefaultAddressResponse response = memberApplicationService.getDefaultAddress();
        return ApiResponse.success(response);
    }
}
