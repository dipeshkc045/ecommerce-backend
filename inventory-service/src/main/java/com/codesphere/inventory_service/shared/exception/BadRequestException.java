package com.codesphere.inventory_service.shared.exception;

public class BadRequestException extends BaseException {

    public BadRequestException(String messageKey, Object... params) {
        super(BaseException.getMessageFromKey(messageKey, params), "BAD_REQUEST", 400);
    }

    public BadRequestException(String messageKey, Throwable cause, Object... params) {
        super(BaseException.getMessageFromKey(messageKey, params), "BAD_REQUEST", 400, cause);
    }
}
