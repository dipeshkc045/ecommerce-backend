package com.codesphere.product.application.dto.common;

import com.codesphere.product.application.service.MessageService;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Standard API response wrapper for all endpoints")
public class GlobalApiResponse<T> {

    @Schema(description = "Indicates if the request was successful", example = "true")
    private boolean success;

    @Schema(description = "Human-readable message describing the result", example = "Product created successfully")
    private String message;

    @Schema(description = "Response data payload")
    private T data;

    @Schema(description = "List of validation or error details, present only on failures")
    private List<ErrorDetail> errors;

    @Schema(description = "Timestamp of the response", example = "2024-01-20T10:30:00")
    private LocalDateTime timestamp;

    private static MessageService messageService;

    // Static setter used by an external injector component (do not annotate DTOs with @Component)
    public static void setMessageService(MessageService service) {
        GlobalApiResponse.messageService = service;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Detailed error information for validation failures")
    public static class ErrorDetail {

        @Schema(description = "Field name that caused the error", example = "email")
        private String field;

        @Schema(description = "Error message", example = "Email is required")
        private String message;

        @Schema(description = "Error code for programmatic handling", example = "VALIDATION_ERROR")
        private String code;
    }

    // Success response with message key
    public static <T> GlobalApiResponse<T> success(String messageKey, T data) {
        String message = messageService != null ? messageService.getSuccessMessage(messageKey) : messageKey;
        return GlobalApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }

    // Success response with data only (no message)
    public static <T> GlobalApiResponse<T> success(T data) {
        return GlobalApiResponse.<T>builder()
                .success(true)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }

    // Error response with message key
    public static <T> GlobalApiResponse<T> error(String messageKey) {
        String message = messageService != null ? messageService.getErrorMessage(messageKey) : messageKey;
        return GlobalApiResponse.<T>builder()
                .success(false)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }

    // Error response with message key and parameters
    public static <T> GlobalApiResponse<T> error(String messageKey, Object... params) {
        String message = messageService != null ? messageService.getErrorMessage(messageKey, params) : messageKey;
        return GlobalApiResponse.<T>builder()
                .success(false)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }

    // Error response with message and error details
    public static <T> GlobalApiResponse<T> error(String messageKey, List<ErrorDetail> errors) {
        String message = messageService != null ? messageService.getErrorMessage(messageKey) : messageKey;
        return GlobalApiResponse.<T>builder()
                .success(false)
                .message(message)
                .errors(errors)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
