package com.codesphere.user_service.application.dto.common;

import com.codesphere.user_service.application.service.MessageService;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GlobalApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private List<ErrorDetail> errors;
    private LocalDateTime timestamp;

    private static MessageService messageService;

    @Component
    public static class MessageServiceInjector {
        @Autowired
        public void setMessageService(MessageService messageService) {
            GlobalApiResponse.messageService = messageService;
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ErrorDetail {
        private String field;
        private String message;
        private String code;
    }

    public static <T> GlobalApiResponse<T> success(T data) {
        return GlobalApiResponse.<T>builder()
                .success(true)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static <T> GlobalApiResponse<T> success(String messageKey, T data) {
        String message = messageService != null ? messageService.getSuccessMessage(messageKey) : messageKey;
        return GlobalApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static <T> GlobalApiResponse<T> error(String message) {
        return GlobalApiResponse.<T>builder()
                .success(false)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static <T> GlobalApiResponse<T> error(String message, List<ErrorDetail> errors) {
        return GlobalApiResponse.<T>builder()
                .success(false)
                .message(message)
                .errors(errors)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static <T> GlobalApiResponse<T> error(String message, String code, int status) {
        ErrorDetail errorDetail = ErrorDetail.builder()
                .code(code)
                .message(message)
                .build();
        return GlobalApiResponse.<T>builder()
                .success(false)
                .message(message)
                .errors(List.of(errorDetail))
                .timestamp(LocalDateTime.now())
                .build();
    }
}