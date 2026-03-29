package com.codesphere.product.shared.exception;

import org.springframework.http.HttpStatus;

public class InsufficientStockException extends BaseException {

    public InsufficientStockException(String messageKey, Object... params) {
        super(getMessageFromKey(messageKey, params), "INSUFFICIENT_STOCK", HttpStatus.BAD_REQUEST.value());
    }
}
