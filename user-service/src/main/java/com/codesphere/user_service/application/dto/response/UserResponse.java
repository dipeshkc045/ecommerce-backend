package com.codesphere.user_service.application.dto.response;

import com.codesphere.user_service.domain.User;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class UserResponse {

    private Long id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String status;
    private Boolean emailVerified;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<AddressResponse> addresses;
    private UserPreferencesResponse preferences;

    public static UserResponse from(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setPhoneNumber(user.getPhoneNumber());
        response.setStatus(user.getStatus().name());
        response.setEmailVerified(user.getEmailVerified());
        response.setCreatedAt(user.getCreatedAt());
        response.setUpdatedAt(user.getUpdatedAt());

        // Legacy relationships - disabled
        // if (user.getAddresses() != null) {
        //     response.setAddresses(user.getAddresses().stream()
        //             .map(AddressResponse::from)
        //             .collect(Collectors.toList()));
        // }

        // if (user.getPreferences() != null) {
        //     response.setPreferences(UserPreferencesResponse.from(user.getPreferences()));
        // }

        return response;
    }
}