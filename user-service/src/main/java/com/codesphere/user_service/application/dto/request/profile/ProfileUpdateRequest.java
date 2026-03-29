package com.codesphere.user_service.application.dto.request.profile;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Request DTO for profile updates.
 * Immutable record for type safety.
 * All fields are optional as this is a partial update request.
 */
public record ProfileUpdateRequest(
        @Size(min = 2, max = 50) String firstName,

        @Size(min = 2, max = 50) String lastName,

        @Email String email,

        @Pattern(regexp = "^[+]?[0-9]{10,15}$") String phone,

        LocalDate dateOfBirth,
        String gender,
        String preferredLanguage,
        String preferredCurrency,
        String timezone) {
}
