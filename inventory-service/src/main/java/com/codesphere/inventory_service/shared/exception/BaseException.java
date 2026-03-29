package com.codesphere.inventory_service.shared.exception;

import com.codesphere.inventory_service.application.service.MessageService;
import lombok.Getter;

@Getter
public abstract class BaseException extends RuntimeException {
    private final String errorCode;
    private final int httpStatus;

    protected static MessageService messageService;

    // Static setter to allow injection from separate component
    public static void setMessageService(MessageService service) {
        BaseException.messageService = service;
    }

    protected BaseException(String message, String errorCode, int httpStatus) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }

    protected BaseException(String message, String errorCode, int httpStatus, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }

    protected static String getMessageFromKey(String messageKey, Object... params) {
        if (messageService != null) {
            return messageService.getErrorMessage(messageKey, params);
        }
        return messageKey;
    }
}
