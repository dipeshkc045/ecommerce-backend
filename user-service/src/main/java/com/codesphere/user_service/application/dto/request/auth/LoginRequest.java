package com.codesphere.user_service.application.dto.request.auth;

import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for user login.
 * Immutable record for type safety.
 */
public record LoginRequest(
        @NotBlank(message = "Email or phone is required") String emailOrPhone,

        @NotBlank(message = "Password is required") String password) {
}
