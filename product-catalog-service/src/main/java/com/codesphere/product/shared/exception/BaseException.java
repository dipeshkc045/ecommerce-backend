package com.codesphere.product.shared.exception;

import com.codesphere.product.application.service.MessageService;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Getter
public abstract class BaseException extends RuntimeException {
    private final String errorCode;
    private final int httpStatus;

    protected static MessageService messageService;

    @Component
    public static class MessageServiceInjector {
        @Autowired
        public void setMessageService(MessageService service) {
            BaseException.messageService = service;
        }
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

    /**
     * Get message from message key with parameters
     */
    protected static String getMessageFromKey(String messageKey, Object... params) {
        if (messageService != null) {
            return messageService.getErrorMessage(messageKey, params);
        }
        return messageKey;
    }
}
