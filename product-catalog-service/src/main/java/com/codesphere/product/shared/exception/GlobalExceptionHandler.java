package com.codesphere.product.shared.exception;

import com.codesphere.product.shared.constant.MessageKeys;
import com.codesphere.product.application.dto.common.GlobalApiResponse;
import com.codesphere.product.application.service.MessageService;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Global exception handler for the entire application.
 * Handles all exceptions and returns consistent API responses using
 * externalized messages.
 */
@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final MessageService messageService;

    @ExceptionHandler(BaseException.class)
    public ResponseEntity<GlobalApiResponse<Object>> handleBaseException(BaseException ex, WebRequest request) {
        log.error("BaseException occurred: {}", ex.getMessage(), ex);
        GlobalApiResponse<Object> response = GlobalApiResponse.error(ex.getMessage());
        return ResponseEntity.status(ex.getHttpStatus()).body(response);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<GlobalApiResponse<Object>> handleResourceNotFoundException(
            ResourceNotFoundException ex, WebRequest request) {
        log.warn("Resource not found: {}", ex.getMessage());
        GlobalApiResponse<Object> response = GlobalApiResponse.error(ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<GlobalApiResponse<Object>> handleBadRequestException(
            BadRequestException ex, WebRequest request) {
        log.warn("Bad request: {}", ex.getMessage());
        GlobalApiResponse<Object> response = GlobalApiResponse.error(ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<GlobalApiResponse<Object>> handleConflictException(
            ConflictException ex, WebRequest request) {
        log.warn("Conflict: {}", ex.getMessage());
        GlobalApiResponse<Object> response = GlobalApiResponse.error(ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<GlobalApiResponse<Object>> handleInsufficientStockException(
            InsufficientStockException ex, WebRequest request) {
        log.warn("Insufficient stock: {}", ex.getMessage());
        GlobalApiResponse<Object> response = GlobalApiResponse.error(ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<GlobalApiResponse<Object>> handleValidationExceptions(
            MethodArgumentNotValidException ex, WebRequest request) {
        log.warn("Validation error: {}", ex.getMessage());
        List<GlobalApiResponse.ErrorDetail> errors = ex.getBindingResult()
                .getAllErrors()
                .stream()
                .map(error -> {
                    String fieldName = ((FieldError) error).getField();
                    String errorMessage = error.getDefaultMessage();
                    return GlobalApiResponse.ErrorDetail.builder()
                            .field(fieldName)
                            .message(errorMessage)
                            .code("VALIDATION_ERROR")
                            .build();
                })
                .collect(Collectors.toList());

        String message = messageService.getErrorMessage(MessageKeys.ERROR_GENERAL_VALIDATION);
        GlobalApiResponse<Object> response = GlobalApiResponse.error(message, errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<GlobalApiResponse<Object>> handleConstraintViolationException(
            ConstraintViolationException ex, WebRequest request) {
        log.warn("Constraint violation: {}", ex.getMessage());
        List<GlobalApiResponse.ErrorDetail> errors = ex.getConstraintViolations()
                .stream()
                .map(violation -> {
                    String fieldName = violation.getPropertyPath().toString();
                    String errorMessage = violation.getMessage();
                    return GlobalApiResponse.ErrorDetail.builder()
                            .field(fieldName)
                            .message(errorMessage)
                            .code("CONSTRAINT_VIOLATION")
                            .build();
                })
                .collect(Collectors.toList());

        String message = messageService.getErrorMessage(MessageKeys.ERROR_VALIDATION_CONSTRAINT);
        GlobalApiResponse<Object> response = GlobalApiResponse.error(message, errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<GlobalApiResponse<Object>> handleDataIntegrityViolationException(
            DataIntegrityViolationException ex, WebRequest request) {
        log.warn("Data integrity violation: {}", ex.getMessage());

        String message;
        Throwable rootCause = ex.getRootCause();
        String rootCauseMessage = rootCause != null ? rootCause.getMessage() : ex.getMessage();

        // Provide more user-friendly error messages for common violations
        if (rootCauseMessage != null) {
            if (rootCauseMessage.contains("duplicate key") || rootCauseMessage.contains("already exists")) {
                message = messageService.getErrorMessage(MessageKeys.ERROR_DATA_INTEGRITY_DUPLICATE);
            } else if (rootCauseMessage.contains("foreign key") || rootCauseMessage.contains("referential integrity")) {
                message = messageService.getErrorMessage(MessageKeys.ERROR_DATA_INTEGRITY_FOREIGN_KEY);
            } else if (rootCauseMessage.contains("not null") || rootCauseMessage.contains("null value")) {
                message = messageService.getErrorMessage(MessageKeys.ERROR_DATA_INTEGRITY_NOT_NULL);
            } else {
                message = rootCauseMessage;
            }
        } else {
            message = messageService.getErrorMessage(MessageKeys.ERROR_DATA_INTEGRITY_DUPLICATE);
        }

        GlobalApiResponse<Object> response = GlobalApiResponse.error(message);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<GlobalApiResponse<Object>> handleIllegalArgumentException(
            IllegalArgumentException ex, WebRequest request) {
        log.warn("Illegal argument: {}", ex.getMessage());
        GlobalApiResponse<Object> response = GlobalApiResponse.error(ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<GlobalApiResponse<Object>> handleHttpRequestMethodNotSupportedException(
            HttpRequestMethodNotSupportedException ex, WebRequest request) {
        log.warn("HTTP method not supported: {}", ex.getMessage());
        String message = messageService.getErrorMessage(MessageKeys.ERROR_HTTP_METHOD_NOT_SUPPORTED,
                ex.getMethod(), ex.getSupportedHttpMethods());
        GlobalApiResponse<Object> response = GlobalApiResponse.error(message);
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(response);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<GlobalApiResponse<Object>> handleHttpMediaTypeNotSupportedException(
            HttpMediaTypeNotSupportedException ex, WebRequest request) {
        log.warn("HTTP media type not supported: {}", ex.getMessage());
        String message = messageService.getErrorMessage(MessageKeys.ERROR_HTTP_MEDIA_TYPE_NOT_SUPPORTED,
                ex.getContentType(), ex.getSupportedMediaTypes());
        GlobalApiResponse<Object> response = GlobalApiResponse.error(message);
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).body(response);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<GlobalApiResponse<Object>> handleMissingServletRequestParameterException(
            MissingServletRequestParameterException ex, WebRequest request) {
        log.warn("Missing request parameter: {}", ex.getMessage());
        String message = messageService.getErrorMessage(MessageKeys.ERROR_VALIDATION_REQUIRED,
                ex.getParameterName());
        GlobalApiResponse<Object> response = GlobalApiResponse.error(message);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<GlobalApiResponse<Object>> handleMethodArgumentTypeMismatchException(
            MethodArgumentTypeMismatchException ex, WebRequest request) {
        log.warn("Method argument type mismatch: {}", ex.getMessage());
        Class<?> requiredType = ex.getRequiredType();
        String typeName = requiredType != null ? requiredType.getSimpleName() : "unknown";
        String message = messageService.getErrorMessage(MessageKeys.ERROR_VALIDATION_INVALID_TYPE,
                ex.getName(), typeName);
        GlobalApiResponse<Object> response = GlobalApiResponse.error(message);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<GlobalApiResponse<Object>> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException ex, WebRequest request) {
        log.warn("HTTP message not readable: {}", ex.getMessage());
        String message = messageService.getErrorMessage(MessageKeys.ERROR_HTTP_MESSAGE_NOT_READABLE);
        GlobalApiResponse<Object> response = GlobalApiResponse.error(message);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<GlobalApiResponse<Object>> handleNoHandlerFoundException(
            NoHandlerFoundException ex, WebRequest request) {
        log.warn("No handler found: {}", ex.getMessage());
        String message = messageService.getErrorMessage(MessageKeys.ERROR_HTTP_ENDPOINT_NOT_FOUND,
                ex.getHttpMethod(), ex.getRequestURL());
        GlobalApiResponse<Object> response = GlobalApiResponse.error(message);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<GlobalApiResponse<Object>> handleRuntimeException(
            RuntimeException ex, WebRequest request) {
        log.error("Runtime exception occurred: {}", ex.getMessage(), ex);
        String message = messageService.getErrorMessage(MessageKeys.ERROR_GENERAL_UNEXPECTED);
        GlobalApiResponse<Object> response = GlobalApiResponse.error(message);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<GlobalApiResponse<Object>> handleGenericException(
            Exception ex, WebRequest request) {
        log.error("Unexpected error occurred: {}", ex.getMessage(), ex);
        String message = messageService.getErrorMessage(MessageKeys.ERROR_GENERAL_UNEXPECTED);
        GlobalApiResponse<Object> response = GlobalApiResponse.error(message);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
