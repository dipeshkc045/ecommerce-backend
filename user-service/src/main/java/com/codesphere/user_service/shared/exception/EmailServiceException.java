package com.codesphere.user_service.shared.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when email service operations fail.
 */
public class EmailServiceException extends BaseException {
    
    public EmailServiceException(String message) {
        super(message, "EMAIL_SERVICE_ERROR", HttpStatus.SERVICE_UNAVAILABLE.value());
    }

    public EmailServiceException(String message, Throwable cause) {
        super(message, "EMAIL_SERVICE_ERROR", HttpStatus.SERVICE_UNAVAILABLE.value(), cause);
    }

    public EmailServiceException(String message, HttpStatus httpStatus) {
        super(message, "EMAIL_SERVICE_ERROR", httpStatus.value());
    }

    public EmailServiceException(String message, HttpStatus httpStatus, Throwable cause) {
        super(message, "EMAIL_SERVICE_ERROR", httpStatus.value(), cause);
    }
}

