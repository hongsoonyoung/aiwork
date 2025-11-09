package com.api.app.domain.member;

import com.api.app.common.exception.ApiException;
import com.api.app.common.exception.ErrorCode;
import com.api.app.dto.request.member.MemberSignupRequest;
import com.api.app.entity.member.MemberAddress;
import com.api.app.entity.member.MemberBase;
import com.api.app.repository.member.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 회원 Domain Service
 * 회원 도메인의 핵심 비즈니스 로직을 처리합니다.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class MemberDomainService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * 회원가입 유효성 검증
     */
    public void validateSignup(MemberSignupRequest request) {
        log.debug("회원가입 유효성 검증 시작: mbrId={}", request.getMbrId());

        // 1. 비밀번호 확인 일치 여부
        if (!request.getMbrPwd().equals(request.getMbrPwdConfirm())) {
            throw new ApiException(ErrorCode.INVALID_INPUT_VALUE, "비밀번호가 일치하지 않습니다.");
        }

        // 2. 아이디 중복 체크
        int idCount = memberRepository.selectMemberIdCount(request.getMbrId());
        if (idCount > 0) {
            throw new ApiException(ErrorCode.DUPLICATE_DATA, "이미 사용 중인 아이디입니다.");
        }

        log.debug("회원가입 유효성 검증 완료");
    }

    /**
     * 회원 등록
     */
    public Long createMember(MemberSignupRequest request) {
        log.debug("회원 등록 시작: mbrId={}", request.getMbrId());

        // 1. 비밀번호 암호화
        String encodedPassword = passwordEncoder.encode(request.getMbrPwd());

        // 2. 회원 Entity 생성
        MemberBase member = MemberBase.builder()
            .mbrId(request.getMbrId())
            .mbrPwd(encodedPassword)
            .mbrNm(request.getMbrNm())
            .birthDt(request.getBirthDt())
            .mbrStatCd("001")  // 활성
            .loginFailCnt(0)
            .useYn("Y")
            .build();

        // 3. 회원 등록
        int inserted = memberRepository.insertMember(member);
        if (inserted == 0) {
            throw new ApiException(ErrorCode.INTERNAL_SERVER_ERROR, "회원 등록 실패");
        }

        Long mbrNo = member.getMbrNo();
        log.debug("회원 등록 완료: mbrNo={}", mbrNo);

        // 4. 회원 주소 등록
        MemberAddress address = MemberAddress.builder()
            .mbrNo(mbrNo)
            .addrZip(request.getAddrZip())
            .addrBase(request.getAddrBase())
            .addrDtl(request.getAddrDtl())
            .dfltAddrYn("Y")
            .useYn("Y")
            .sysRegId(request.getMbrId())
            .sysModId(request.getMbrId())
            .build();

        int addressInserted = memberRepository.insertMemberAddress(address);
        if (addressInserted == 0) {
            throw new ApiException(ErrorCode.INTERNAL_SERVER_ERROR, "회원 주소 등록 실패");
        }

        log.debug("회원 주소 등록 완료: mbrNo={}", mbrNo);
        return mbrNo;
    }

    /**
     * 로그인 검증
     */
    public MemberBase authenticateMember(String mbrId, String mbrPwd) {
        log.debug("로그인 검증 시작: mbrId={}", mbrId);

        // 1. 회원 조회
        MemberBase member = memberRepository.selectMemberByMbrId(mbrId);
        if (member == null) {
            throw new ApiException(ErrorCode.MEMBER_NOT_FOUND, "아이디 또는 비밀번호가 일치하지 않습니다.");
        }

        // 2. 계정 잠금 여부 확인
        if (member.isLocked()) {
            throw new ApiException(ErrorCode.ACCOUNT_LOCKED,
                "로그인 실패 횟수 초과로 계정이 잠겼습니다. 관리자에게 문의하세요.");
        }

        // 3. 활성 회원 여부 확인
        if (!member.isActive()) {
            throw new ApiException(ErrorCode.ACCOUNT_INACTIVE, "비활성화된 계정입니다.");
        }

        // 4. 비밀번호 검증
        if (!passwordEncoder.matches(mbrPwd, member.getMbrPwd())) {
            // 로그인 실패 횟수 증가
            memberRepository.updateLoginFailCnt(mbrId);
            throw new ApiException(ErrorCode.INVALID_PASSWORD, "아이디 또는 비밀번호가 일치하지 않습니다.");
        }

        // 5. 로그인 성공 - 실패 횟수 초기화
        if (member.getLoginFailCnt() != null && member.getLoginFailCnt() > 0) {
            memberRepository.updateLoginFailCntReset(mbrId);
        }

        log.debug("로그인 검증 완료: mbrNo={}", member.getMbrNo());
        return member;
    }
}
