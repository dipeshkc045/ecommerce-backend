package com.codesphere.user_service.application.dto.request.address;

import com.codesphere.user_service.domain.address.entity.Address;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Request DTO for address operations.
 * Immutable record for type safety and conciseness.
 */
public record AddressRequest(
        @NotBlank(message = "Address line 1 is required")
        String addressLine1,

        String addressLine2,

        @NotBlank(message = "Address line is required")
        String city,

        @NotBlank(message = "State is required")
        String state,

        @NotBlank(message = "Country is required")
        String country,

        @NotBlank(message = "Zip code is required")
        String zipCode,

        String landmark,

        @NotNull(message = "Address type is required")
        Address.AddressType type,

        Boolean isDefault,

        String label
) {
    public AddressRequest {
        if (isDefault == null) {
            isDefault = false;
        }
    }
}
