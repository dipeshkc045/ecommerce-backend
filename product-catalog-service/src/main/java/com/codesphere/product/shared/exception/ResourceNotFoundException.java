package com.codesphere.product.shared.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends BaseException {

    public ResourceNotFoundException(String messageKey, Object... params) {
        super(getMessageFromKey(messageKey, params), "RESOURCE_NOT_FOUND", HttpStatus.NOT_FOUND.value());
    }
}
