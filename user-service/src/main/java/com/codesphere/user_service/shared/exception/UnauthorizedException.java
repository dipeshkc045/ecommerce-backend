package com.codesphere.user_service.shared.exception;

import org.springframework.http.HttpStatus;

public class UnauthorizedException extends BaseException {
    public UnauthorizedException(String messageKey, Object... params) {
        super(getMessageFromKey(messageKey, params), "UNAUTHORIZED", HttpStatus.UNAUTHORIZED.value());
    }
}
