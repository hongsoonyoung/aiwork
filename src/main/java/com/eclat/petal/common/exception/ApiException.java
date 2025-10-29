package com.eclat.petal.common.exception;

/**
 * API 예외 (BusinessException과 동일)
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
public class ApiException extends BusinessException {

    public ApiException(ErrorCode errorCode) {
        super(errorCode);
    }

    public ApiException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }
}
