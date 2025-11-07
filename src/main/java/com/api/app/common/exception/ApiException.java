package com.api.app.common.exception;

import lombok.Getter;

/**
 * API 예외 클래스
 */
@Getter
public class ApiException extends RuntimeException {

    private final ErrorCode errorCode;
    private final String customMessage;

    public ApiException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
        this.customMessage = null;
    }

    public ApiException(ErrorCode errorCode, String customMessage) {
        super(customMessage);
        this.errorCode = errorCode;
        this.customMessage = customMessage;
    }

    public String getMessage() {
        return customMessage != null ? customMessage : errorCode.getMessage();
    }
}
