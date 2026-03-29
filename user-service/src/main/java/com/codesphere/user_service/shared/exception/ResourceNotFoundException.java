package com.codesphere.user_service.shared.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends BaseException {
    public ResourceNotFoundException(String message) {
        super(message, "RESOURCE_NOT_FOUND", HttpStatus.NOT_FOUND.value());
    }

    public ResourceNotFoundException(String messageKey, Object... params) {
        super(getMessageFromKey(messageKey, params), "RESOURCE_NOT_FOUND", HttpStatus.NOT_FOUND.value());
    }
}
