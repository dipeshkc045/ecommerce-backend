package com.codesphere.user_service.shared.exception;

import org.springframework.http.HttpStatus;

public class ConflictException extends BaseException {
    public ConflictException(String messageKey, Object... params) {
        super(getMessageFromKey(messageKey, params), "CONFLICT", HttpStatus.CONFLICT.value());
    }
}
