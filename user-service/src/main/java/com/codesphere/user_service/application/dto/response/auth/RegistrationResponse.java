package com.codesphere.user_service.application.dto.response.auth;

import com.codesphere.user_service.domain.common.UserType;

import java.util.UUID;

/**
 * Response DTO for user registration.
 * Immutable record for type safety.
 */
public record RegistrationResponse(
        UUID userId,
        String email,
        UserType userType,
        String status,
        String message,
        Boolean requiresEmailVerification,
        Boolean requiresPhoneVerification,
        Boolean requiresKycVerification) {
}
