package com.eclat.petal.member.service;

import com.eclat.petal.common.exception.BusinessException;
import com.eclat.petal.common.exception.ErrorCode;
import com.eclat.petal.config.jwt.JwtTokenProvider;
import com.eclat.petal.member.dto.LoginRequest;
import com.eclat.petal.member.dto.LoginResponse;
import com.eclat.petal.member.dto.MemberSignupRequest;
import com.eclat.petal.member.dto.MemberSignupResponse;
import com.eclat.petal.member.mapper.MemberMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberMapper memberMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * 회원 가입
     * @param request 회원 가입 요청
     * @return 회원 가입 응답
     */
    @Transactional
    public MemberSignupResponse signup(MemberSignupRequest request) {

        // 1. 중복 체크
        if (memberMapper.existsByMbrId(request.getMbrId()) > 0) {
            log.warn("회원 가입 실패 - 이미 존재하는 ID: {}", request.getMbrId());
            throw new BusinessException(ErrorCode.MEMBER_ALREADY_EXISTS);
        }

        // 2. 회원 번호 생성
        Long mbrNo = memberMapper.generateMbrNo();
        log.info("신규 회원 번호 생성: {}", mbrNo);

        // 3. 비밀번호 암호화
        String encodedPwd = passwordEncoder.encode(request.getMbrPwd());

        // 4. 회원 기본 정보 INSERT
        String mbrStatCd = "10"; // 정상 상태
        Map<String, Object> memberParams = new HashMap<>();
        memberParams.put("mbrNo", mbrNo);
        memberParams.put("mbrId", request.getMbrId());
        memberParams.put("encodedPwd", encodedPwd);
        memberParams.put("mbrNm", request.getMbrNm());
        memberParams.put("birthDt", request.getBirthDt());
        memberParams.put("addrZip", request.getAddrZip());
        memberParams.put("addrBase", request.getAddrBase());
        memberParams.put("addrDtl", request.getAddrDtl());
        memberParams.put("mbrStatCd", mbrStatCd);

        int insertedMember = memberMapper.insertMember(memberParams);
        if (insertedMember == 0) {
            log.error("회원 기본 정보 INSERT 실패: mbrNo={}", mbrNo);
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
        log.info("회원 기본 정보 INSERT 성공: mbrNo={}, mbrId={}", mbrNo, request.getMbrId());

        // 5. 회원 배송지 INSERT (주소가 있는 경우)
        if (request.getAddrZip() != null && !request.getAddrZip().isEmpty()) {
            Map<String, Object> addressParams = new HashMap<>();
            addressParams.put("mbrNo", mbrNo);
            addressParams.put("addrSeq", 1);
            addressParams.put("addrNm", "기본 배송지");
            addressParams.put("rcvrNm", request.getMbrNm());
            addressParams.put("rcvrTel", null);
            addressParams.put("addrZip", request.getAddrZip());
            addressParams.put("addrBase", request.getAddrBase());
            addressParams.put("addrDtl", request.getAddrDtl());
            addressParams.put("dfltAddrYn", "Y");
            addressParams.put("regId", request.getMbrId());

            int insertedAddress = memberMapper.insertMemberAddress(addressParams);
            log.info("회원 배송지 INSERT: mbrNo={}, result={}", mbrNo, insertedAddress);
        }

        // 6. 회원 적립금 합계 초기화
        int insertedPointSum = memberMapper.insertMemberPointSum(mbrNo);
        if (insertedPointSum == 0) {
            log.error("회원 적립금 합계 INSERT 실패: mbrNo={}", mbrNo);
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
        log.info("회원 적립금 합계 INSERT 성공: mbrNo={}", mbrNo);

        // 7. 회원 상태 이력 INSERT (최초 가입)
        LocalDateTime now = LocalDateTime.now();
        Map<String, Object> statusHistoryParams = new HashMap<>();
        statusHistoryParams.put("mbrNo", mbrNo);
        statusHistoryParams.put("statSeq", 1);
        statusHistoryParams.put("mbrStatCd", mbrStatCd);
        statusHistoryParams.put("statChgRsn", "신규 회원 가입");
        statusHistoryParams.put("effStrtDtm", Timestamp.valueOf(now));
        statusHistoryParams.put("effEndDtm", null);
        statusHistoryParams.put("regId", request.getMbrId());

        int insertedStatusHistory = memberMapper.insertMemberStatusHistory(statusHistoryParams);
        if (insertedStatusHistory == 0) {
            log.error("회원 상태 이력 INSERT 실패: mbrNo={}", mbrNo);
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
        log.info("회원 상태 이력 INSERT 성공: mbrNo={}, mbrStatCd={}", mbrNo, mbrStatCd);

        // 8. 응답 생성
        return MemberSignupResponse.of(
            mbrNo,
            request.getMbrId(),
            request.getMbrNm(),
            mbrStatCd
        );
    }

    /**
     * 회원 ID로 회원 조회
     * @param mbrId 회원 ID
     * @return 회원 정보
     */
    @Transactional(readOnly = true)
    public Map<String, Object> findByMbrId(String mbrId) {
        Map<String, Object> member = memberMapper.findByMbrId(mbrId);
        if (member == null) {
            throw new BusinessException(ErrorCode.MEMBER_NOT_FOUND);
        }
        return member;
    }

    /**
     * 회원 번호로 회원 조회
     * @param mbrNo 회원 번호
     * @return 회원 정보
     */
    @Transactional(readOnly = true)
    public Map<String, Object> findByMbrNo(Long mbrNo) {
        Map<String, Object> member = memberMapper.findByMbrNo(mbrNo);
        if (member == null) {
            throw new BusinessException(ErrorCode.MEMBER_NOT_FOUND);
        }
        return member;
    }

    /**
     * 로그인
     * @param request 로그인 요청
     * @return 로그인 응답 (JWT 토큰 + 회원 정보)
     */
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        log.info("로그인 시도: mbrId={}", request.getMbrId());

        // 1. 회원 조회
        Map<String, Object> member = memberMapper.findByMbrId(request.getMbrId());
        if (member == null) {
            log.warn("로그인 실패 - 존재하지 않는 ID: {}", request.getMbrId());
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
        }

        // 2. 비밀번호 검증
        String encodedPwd = (String) member.get("mbrPwd");
        if (!passwordEncoder.matches(request.getMbrPwd(), encodedPwd)) {
            log.warn("로그인 실패 - 비밀번호 불일치: {}", request.getMbrId());
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
        }

        // 3. 회원 상태 확인
        String mbrStatCd = (String) member.get("mbrStatCd");
        if (!"10".equals(mbrStatCd)) {
            log.warn("로그인 실패 - 비정상 회원 상태: mbrId={}, mbrStatCd={}", request.getMbrId(), mbrStatCd);
            throw new BusinessException(ErrorCode.MEMBER_STATUS_INVALID);
        }

        // 4. JWT 토큰 생성
        Long mbrNo = ((Number) member.get("mbrNo")).longValue();
        String accessToken = jwtTokenProvider.createAccessToken(mbrNo, request.getMbrId());
        String refreshToken = jwtTokenProvider.createRefreshToken(mbrNo);

        log.info("로그인 성공: mbrNo={}, mbrId={}", mbrNo, request.getMbrId());

        // 5. 응답 생성
        LoginResponse.MemberInfo memberInfo = LoginResponse.MemberInfo.builder()
                .mbrNo(mbrNo)
                .mbrId((String) member.get("mbrId"))
                .mbrNm((String) member.get("mbrNm"))
                .birthDt((String) member.get("birthDt"))
                .addrZip((String) member.get("addrZip"))
                .addrBase((String) member.get("addrBase"))
                .addrDtl((String) member.get("addrDtl"))
                .mbrStatCd(mbrStatCd)
                .build();

        return LoginResponse.of(accessToken, refreshToken, memberInfo);
    }
}
