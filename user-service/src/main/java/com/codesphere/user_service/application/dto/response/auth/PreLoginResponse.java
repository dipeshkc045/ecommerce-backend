package com.codesphere.user_service.application.dto.response.auth;

/**
 * Response DTO for pre-login token generation.
 * Immutable record for type safety.
 */
public record PreLoginResponse(
        String accessToken,
        String tokenType,
        Long expiresIn,
        String scope) {
    /**
     * Compact constructor with default values.
     */
    public PreLoginResponse {
        if (tokenType == null || tokenType.isBlank()) {
            tokenType = "Bearer";
        }
    }

    /**
     * Factory method for common use case.
     */
    public static PreLoginResponse of(String accessToken, Long expiresIn) {
        return new PreLoginResponse(accessToken, "Bearer", expiresIn, null);
    }
}