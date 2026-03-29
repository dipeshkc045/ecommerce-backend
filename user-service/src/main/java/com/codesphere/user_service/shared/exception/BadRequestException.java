package com.codesphere.user_service.shared.exception;

import org.springframework.http.HttpStatus;

public class BadRequestException extends BaseException {
    public BadRequestException(String messageKey, Object... params) {
        super(getMessageFromKey(messageKey, params), "BAD_REQUEST", HttpStatus.BAD_REQUEST.value());
    }

    public BadRequestException(String message, Throwable cause) {
        super(message, "BAD_REQUEST", HttpStatus.BAD_REQUEST.value(), cause);
    }
}
