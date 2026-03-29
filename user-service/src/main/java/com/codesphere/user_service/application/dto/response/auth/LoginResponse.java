package com.codesphere.user_service.application.dto.response.auth;

import com.codesphere.user_service.domain.common.UserType;

import java.util.UUID;

/**
 * Response DTO for user login.
 * Immutable record for type safety.
 */
public record LoginResponse(
        UUID userId,
        String email,
        UserType userType,
        String accessToken,
        String refreshToken,
        String tokenType,
        Long expiresIn,
        Boolean requiresVerification,
        Boolean requiresKycVerification) {
    /**
     * Compact constructor with default values.
     */
    public LoginResponse {
        if (tokenType == null || tokenType.isBlank()) {
            tokenType = "Bearer";
        }
    }

    /**
     * Builder-style constructor for common use case.
     */
    public static LoginResponse of(
            UUID userId,
            String email,
            UserType userType,
            String accessToken,
            Long expiresIn,
            Boolean requiresVerification) {
        return new LoginResponse(
                userId,
                email,
                userType,
                accessToken,
                null, // refreshToken
                "Bearer",
                expiresIn,
                requiresVerification,
                false // requiresKycVerification
        );
    }
}
