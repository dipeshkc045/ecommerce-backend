package com.codesphere.user_service.shared.exception;

import org.springframework.http.HttpStatus;

public class ForbiddenException extends BaseException {
    public ForbiddenException(String messageKey, Object... params) {
        super(getMessageFromKey(messageKey, params), "FORBIDDEN", HttpStatus.FORBIDDEN.value());
    }
}
