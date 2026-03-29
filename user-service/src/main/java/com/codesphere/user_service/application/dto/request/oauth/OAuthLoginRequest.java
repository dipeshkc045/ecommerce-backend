package com.codesphere.user_service.application.dto.request.oauth;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OAuthLoginRequest {
    @NotBlank(message = "OAuth token is required")
    private String token;

    private String provider; // GOOGLE, FACEBOOK, APPLE
}

