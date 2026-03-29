package com.codesphere.user_service.application.dto.response.security;

import com.codesphere.user_service.domain.security.entity.LoginHistory;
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
public class LoginHistoryResponse {
    private UUID id;
    private LocalDateTime loginTimestamp;
    private String ipAddress;
    private String deviceName;
    private String deviceType;
    private String browser;
    private String operatingSystem;
    private LoginHistory.LoginStatus status;
    private String failureReason;
}

