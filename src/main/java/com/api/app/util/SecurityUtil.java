package com.api.app.util;

import com.api.app.common.exception.ApiException;
import com.api.app.common.exception.ErrorCode;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Security 유틸리티
 * 회원 정보를 조회하는 공통 유틸리티
 */
public class SecurityUtil {

    /**
     * 현재 로그인한 회원번호 조회
     * FO <-> API간, API layer간 파라미터로 회원정보를 전달하지 않고
     * SecurityContext에서 직접 조회합니다.
     */
    public static Long getCurrentMemberNo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "로그인이 필요합니다.");
        }

        try {
            return Long.parseLong(authentication.getName());
        } catch (NumberFormatException e) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "유효하지 않은 회원 정보입니다.");
        }
    }

    /**
     * 현재 로그인한 회원번호를 String으로 조회
     */
    public static String getCurrentMemberNoAsString() {
        return String.valueOf(getCurrentMemberNo());
    }
}
