package com.codesphere.inventory_service.shared.exception;

public class ConflictException extends BaseException {

    public ConflictException(String messageKey, Object... params) {
        super(BaseException.getMessageFromKey(messageKey, params), "CONFLICT", 409);
    }
}
