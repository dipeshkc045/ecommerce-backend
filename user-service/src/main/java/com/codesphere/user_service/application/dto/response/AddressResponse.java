package com.codesphere.user_service.application.dto.response;

import com.codesphere.user_service.domain.address.entity.Address;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class AddressResponse {

    private UUID id;
    private UUID userId;
    private String userType;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String country;
    private String zipCode;
    private String landmark;
    private String type;
    private Boolean isDefault;
    private Boolean isActive;
    private String label;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static AddressResponse from(Address address) {
        AddressResponse response = new AddressResponse();
        response.setId(address.getId());
        response.setUserId(address.getUserId());
        response.setUserType(address.getUserType() != null ? address.getUserType().name() : null);
        response.setAddressLine1(address.getAddressLine1());
        response.setAddressLine2(address.getAddressLine2());
        response.setCity(address.getCity());
        response.setState(address.getState());
        response.setCountry(address.getCountry());
        response.setZipCode(address.getZipCode());
        response.setLandmark(address.getLandmark());
        response.setType(address.getType() != null ? address.getType().name() : null);
        response.setIsDefault(address.getIsDefault());
        response.setIsActive(address.getIsActive());
        response.setLabel(address.getLabel());
        response.setCreatedAt(address.getCreatedAt());
        response.setUpdatedAt(address.getUpdatedAt());
        return response;
    }
}