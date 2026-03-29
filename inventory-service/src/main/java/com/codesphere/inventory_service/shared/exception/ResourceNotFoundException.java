package com.codesphere.inventory_service.shared.exception;

public class ResourceNotFoundException extends BaseException {

    public ResourceNotFoundException(String messageKey, Object... params) {
        super(BaseException.getMessageFromKey(messageKey, params), "NOT_FOUND", 404);
    }
}
