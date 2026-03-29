package com.codesphere.user_service.application.dto.request.mfa;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class MfaVerifyRequest {
    @NotBlank(message = "MFA code is required")
    private String code;

    private String backupCode; // Alternative to code
}

