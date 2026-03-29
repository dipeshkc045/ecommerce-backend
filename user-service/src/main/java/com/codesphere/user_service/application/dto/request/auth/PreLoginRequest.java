package com.codesphere.user_service.application.dto.request.auth;

import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for pre-login token generation.
 * Immutable record for type safety.
 */
public record PreLoginRequest(
        /**
         * Username for login.
         * In your system this can be an email, phone, or username,
         * but at API level we treat it as a single "username" field.
         */
        @NotBlank(message = "Username is required") String username,

        /**
         * Raw password entered by the user.
         * NOTE: In the current flow the password is validated in the /login API.
         * We accept it here to match the contract (username + password in pre-login),
         * but the actual verification happens during the login step.
         */
        @NotBlank(message = "Password is required") String password) {
}