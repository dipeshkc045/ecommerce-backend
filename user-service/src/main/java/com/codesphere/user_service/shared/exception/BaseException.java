package com.codesphere.user_service.shared.exception;

import com.codesphere.user_service.application.service.MessageService;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Getter
public abstract class BaseException extends RuntimeException {
    private final String errorCode;
    private final int httpStatus;

    private static MessageService messageService;

    @Component
    public static class MessageServiceInjector {
        @Autowired
        public void setMessageService(MessageService messageService) {
            BaseException.messageService = messageService;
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
     * Helper method to get message from message key
     */
    protected static String getMessageFromKey(String messageKey, Object... params) {
        if (messageService != null) {
            return messageService.getErrorMessage(messageKey, params);
        }
        return messageKey;
    }
}
