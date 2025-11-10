package com.api.app.service.member;

import com.eclat.petal.config.jwt.JwtTokenProvider;
import com.api.app.domain.member.MemberDomainService;
import com.api.app.dto.request.member.LoginRequest;
import com.api.app.dto.request.member.MemberSignupRequest;
import com.api.app.dto.response.member.DefaultAddressResponse;
import com.api.app.dto.response.member.LoginResponse;
import com.api.app.dto.response.member.MemberSignupResponse;
import com.api.app.entity.member.MemberBase;
import com.api.app.repository.member.MemberRepository;
import com.api.app.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 회원 Application Service
 * 비즈니스 프로세스의 오케스트레이션만 담당합니다.
 * 실제 비즈니스 로직은 Domain Service에 위임합니다.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class MemberApplicationService {

    private final MemberDomainService memberDomainService;
    private final JwtTokenProvider jwtTokenProvider;
    private final MemberRepository memberRepository;

    /**
     * 회원가입
     * PRD 2.1.1 회원가입 요구사항
     */
    @Transactional
    public MemberSignupResponse signup(MemberSignupRequest request) {
        log.info("회원가입 시작: mbrId={}", request.getMbrId());

        // 1. 회원가입 유효성 검증
        memberDomainService.validateSignup(request);

        // 2. 회원 등록
        Long mbrNo = memberDomainService.createMember(request);

        MemberSignupResponse response = MemberSignupResponse.builder()
            .mbrNo(mbrNo)
            .mbrId(request.getMbrId())
            .mbrNm(request.getMbrNm())
            .message("회원가입이 완료되었습니다")
            .build();

        log.info("회원가입 완료: mbrNo={}", mbrNo);
        return response;
    }

    /**
     * 로그인
     * PRD 2.1.2 로그인 요구사항
     */
    public LoginResponse login(LoginRequest request) {
        log.info("로그인 시작: mbrId={}", request.getMbrId());

        // 1. 로그인 검증
        MemberBase member = memberDomainService.authenticateMember(
            request.getMbrId(),
            request.getMbrPwd()
        );

        // 2. JWT 토큰 생성
        String accessToken = jwtTokenProvider.createAccessToken(
            member.getMbrNo(),
            member.getMbrId()
        );
        String refreshToken = jwtTokenProvider.createRefreshToken(
            member.getMbrNo()
        );

        LoginResponse response = LoginResponse.builder()
            .accessToken(accessToken)
            .refreshToken(refreshToken)
            .mbrNo(member.getMbrNo())
            .mbrNm(member.getMbrNm())
            .message("로그인 성공")
            .build();

        log.info("로그인 완료: mbrNo={}", member.getMbrNo());
        return response;
    }

    /**
     * 기본 배송지 조회
     * 회원의 기본 배송지 정보를 조회합니다.
     */
    public DefaultAddressResponse getDefaultAddress() {
        Long mbrNo = SecurityUtil.getCurrentMemberNo();
        log.info("기본 배송지 조회 시작: mbrNo={}", mbrNo);

        DefaultAddressResponse response = memberRepository.selectDefaultAddress(mbrNo);

        log.info("기본 배송지 조회 완료: mbrNo={}, addrSeq={}",
            mbrNo, response != null ? response.getAddrSeq() : null);
        return response;
    }
}
