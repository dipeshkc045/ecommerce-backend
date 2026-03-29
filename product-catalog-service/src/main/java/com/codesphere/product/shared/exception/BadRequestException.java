package com.codesphere.product.shared.exception;

import org.springframework.http.HttpStatus;

public class BadRequestException extends BaseException {

    public BadRequestException(String messageKey, Object... params) {
        super(getMessageFromKey(messageKey, params), "BAD_REQUEST", HttpStatus.BAD_REQUEST.value());
    }

    public BadRequestException(String messageKey, Throwable cause, Object... params) {
        super(getMessageFromKey(messageKey, params), "BAD_REQUEST", HttpStatus.BAD_REQUEST.value(), cause);
    }
}
