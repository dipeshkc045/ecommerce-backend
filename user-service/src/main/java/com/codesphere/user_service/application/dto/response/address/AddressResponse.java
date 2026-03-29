package com.codesphere.user_service.application.dto.response.address;

import com.codesphere.user_service.domain.address.entity.Address;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddressResponse {
    private UUID id;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String country;
    private String zipCode;
    private String landmark;
    private Address.AddressType type;
    private Boolean isDefault;
    private Boolean isActive;
    private String label;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

