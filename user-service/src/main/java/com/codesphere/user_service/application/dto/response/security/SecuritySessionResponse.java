package com.codesphere.user_service.application.dto.response.security;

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
public class SecuritySessionResponse {
    private UUID id;
    private String deviceName;
    private String deviceType;
    private String browser;
    private String operatingSystem;
    private String ipAddress;
    private Boolean isActive;
    private LocalDateTime lastActivityAt;
    private LocalDateTime createdAt;
}

