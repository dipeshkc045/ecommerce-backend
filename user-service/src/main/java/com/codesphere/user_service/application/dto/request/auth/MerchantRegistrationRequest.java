package com.codesphere.user_service.application.dto.request.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for merchant registration.
 * Immutable record for type safety and conciseness.
 */
public record MerchantRegistrationRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        String email,

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Phone number must be valid")
        String phone,

        @NotBlank(message = "First name is required")
        @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters")
        String lastName,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
                message = "Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character")
        String password,

        @NotBlank(message = "Business name is required")
        @Size(min = 2, max = 100, message = "Business name must be between 2 and 100 characters")
        String businessName,

        @NotBlank(message = "Tax ID is required")
        @Size(min = 5, max = 50, message = "Tax ID must be between 5 and 50 characters")
        String taxId,

        @NotBlank(message = "Business address is required")
        String businessAddress,

        @NotBlank(message = "Business city is required")
        String businessCity,

        @NotBlank(message = "Business state is required")
        String businessState,

        @NotBlank(message = "Business country is required")
        String businessCountry,

        @NotBlank(message = "Business zip code is required")
        String businessZipCode,

        String bankAccountNumber,
        
        String bankName,
        
        String bankIfscCode
) {
}
