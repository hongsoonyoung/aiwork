package com.eclat.petal.member.controller;

import com.eclat.petal.common.dto.ApiResponse;
import com.eclat.petal.config.jwt.JwtTokenProvider;
import com.eclat.petal.member.dto.*;
import com.eclat.petal.member.mapper.DeliveryAddressMapper;
import com.eclat.petal.member.service.MemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/member")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;
    private final DeliveryAddressMapper deliveryAddressMapper;
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * 회원 가입
     * POST /api/member/signup
     *
     * @param request 회원 가입 요청
     * @return 회원 가입 응답
     */
    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<MemberSignupResponse>> signup(
            @Valid @RequestBody MemberSignupRequest request
    ) {
        log.info("회원 가입 요청: mbrId={}, mbrNm={}", request.getMbrId(), request.getMbrNm());

        MemberSignupResponse response = memberService.signup(request);

        log.info("회원 가입 성공: mbrNo={}, mbrId={}", response.getMbrNo(), response.getMbrId());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("회원 가입이 완료되었습니다.", response));
    }

    /**
     * 회원 ID 중복 체크
     * GET /api/member/check-id?mbrId=xxx
     *
     * @param mbrId 회원 ID
     * @return 사용 가능 여부
     */
    @GetMapping("/check-id")
    public ResponseEntity<ApiResponse<Boolean>> checkMbrId(
            @RequestParam("mbrId") String mbrId
    ) {
        log.info("회원 ID 중복 체크: mbrId={}", mbrId);

        try {
            memberService.findByMbrId(mbrId);
            // 회원이 존재하면 사용 불가
            return ResponseEntity.ok(ApiResponse.success("이미 사용 중인 아이디입니다.", false));
        } catch (Exception e) {
            // 회원이 존재하지 않으면 사용 가능
            return ResponseEntity.ok(ApiResponse.success("사용 가능한 아이디입니다.", true));
        }
    }

    /**
     * 로그인
     * POST /api/member/login
     *
     * @param request 로그인 요청
     * @return JWT 토큰 및 회원 정보
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request
    ) {
        log.info("로그인 요청: mbrId={}", request.getMbrId());

        LoginResponse response = memberService.login(request);

        log.info("로그인 성공: mbrId={}", request.getMbrId());

        return ResponseEntity.ok(ApiResponse.success("로그인에 성공했습니다.", response));
    }

    /**
     * 배송지 목록 조회
     * GET /api/member/addresses
     */
    @GetMapping("/addresses")
    public ResponseEntity<ApiResponse<List<DeliveryAddressResponse>>> getAddressList(
            @RequestHeader("Authorization") String token
    ) {
        Long mbrNo = jwtTokenProvider.getMemberNo(token.substring(7));
        List<DeliveryAddressResponse> addresses = deliveryAddressMapper.selectAddressList(mbrNo);
        return ResponseEntity.ok(ApiResponse.success(addresses));
    }

    /**
     * 기본 배송지 조회
     * GET /api/member/addresses/default
     */
    @GetMapping("/addresses/default")
    public ResponseEntity<ApiResponse<DeliveryAddressResponse>> getDefaultAddress(
            @RequestHeader("Authorization") String token
    ) {
        Long mbrNo = jwtTokenProvider.getMemberNo(token.substring(7));
        DeliveryAddressResponse address = deliveryAddressMapper.selectDefaultAddress(mbrNo);
        return ResponseEntity.ok(ApiResponse.success(address));
    }

    /**
     * 배송지 추가
     * POST /api/member/addresses
     */
    @PostMapping("/addresses")
    public ResponseEntity<ApiResponse<Void>> addAddress(
            @RequestHeader("Authorization") String token,
            @Valid @RequestBody DeliveryAddressRequest request
    ) {
        Long mbrNo = jwtTokenProvider.getMemberNo(token.substring(7));
        Integer nextSeq = deliveryAddressMapper.selectNextAddrSeq(mbrNo);

        if (request.getDfltYn()) {
            deliveryAddressMapper.clearDefaultAddress(mbrNo);
        }

        Map<String, Object> params = new HashMap<>();
        params.put("mbrNo", mbrNo);
        params.put("addrSeq", nextSeq);
        params.put("addrNm", request.getAddrNm());
        params.put("rcvrNm", request.getRcvrNm());
        params.put("rcvrTel", request.getRcvrTel());
        params.put("addrZip", request.getAddrZip());
        params.put("addrBase", request.getAddrBase());
        params.put("addrDtl", request.getAddrDtl());
        params.put("dfltYn", request.getDfltYn() ? "Y" : "N");
        params.put("regId", String.valueOf(mbrNo));

        deliveryAddressMapper.insertAddress(params);

        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("배송지가 추가되었습니다.", null));
    }

    /**
     * 배송지 수정
     * PUT /api/member/addresses/{addrSeq}
     */
    @PutMapping("/addresses/{addrSeq}")
    public ResponseEntity<ApiResponse<Void>> updateAddress(
            @RequestHeader("Authorization") String token,
            @PathVariable Integer addrSeq,
            @Valid @RequestBody DeliveryAddressRequest request
    ) {
        Long mbrNo = jwtTokenProvider.getMemberNo(token.substring(7));

        if (request.getDfltYn()) {
            deliveryAddressMapper.clearDefaultAddress(mbrNo);
        }

        Map<String, Object> params = new HashMap<>();
        params.put("mbrNo", mbrNo);
        params.put("addrSeq", addrSeq);
        params.put("addrNm", request.getAddrNm());
        params.put("rcvrNm", request.getRcvrNm());
        params.put("rcvrTel", request.getRcvrTel());
        params.put("addrZip", request.getAddrZip());
        params.put("addrBase", request.getAddrBase());
        params.put("addrDtl", request.getAddrDtl());
        params.put("dfltYn", request.getDfltYn() ? "Y" : "N");
        params.put("updId", String.valueOf(mbrNo));

        deliveryAddressMapper.updateAddress(params);

        return ResponseEntity.ok(ApiResponse.success("배송지가 수정되었습니다.", null));
    }

    /**
     * 배송지 삭제
     * DELETE /api/member/addresses/{addrSeq}
     */
    @DeleteMapping("/addresses/{addrSeq}")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(
            @RequestHeader("Authorization") String token,
            @PathVariable Integer addrSeq
    ) {
        Long mbrNo = jwtTokenProvider.getMemberNo(token.substring(7));
        deliveryAddressMapper.deleteAddress(mbrNo, addrSeq);
        return ResponseEntity.ok(ApiResponse.success("배송지가 삭제되었습니다.", null));
    }

    /**
     * 기본 배송지로 설정
     * PUT /api/member/addresses/{addrSeq}/default
     */
    @PutMapping("/addresses/{addrSeq}/default")
    public ResponseEntity<ApiResponse<Void>> setDefaultAddress(
            @RequestHeader("Authorization") String token,
            @PathVariable Integer addrSeq
    ) {
        Long mbrNo = jwtTokenProvider.getMemberNo(token.substring(7));
        deliveryAddressMapper.clearDefaultAddress(mbrNo);
        deliveryAddressMapper.setDefaultAddress(mbrNo, addrSeq);
        return ResponseEntity.ok(ApiResponse.success("기본 배송지로 설정되었습니다.", null));
    }
}
