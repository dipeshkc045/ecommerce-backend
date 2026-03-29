package com.codesphere.inventory_service.shared.exception;

public class InsufficientStockException extends BaseException {

    public InsufficientStockException(String messageKey, Object... params) {
        super(BaseException.getMessageFromKey(messageKey, params), "INSUFFICIENT_STOCK", 400);
    }
}
