package com.codesphere.user_service.application.dto.response.verification;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VerificationResponse {
    private Boolean emailVerified;
    private Boolean phoneVerified;
    private Boolean accountActive;
    private String message;
}

