package com.codesphere.user_service.application.dto.response.profile;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileResponse {
    private UUID userId;
    private String email;
    private String phone;
    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;
    private String gender;
    private String profilePictureUrl;
    private String preferredLanguage;
    private String preferredCurrency;
    private String timezone;
    private Boolean emailVerified;
    private Boolean phoneVerified;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime lastLoginAt;
}

