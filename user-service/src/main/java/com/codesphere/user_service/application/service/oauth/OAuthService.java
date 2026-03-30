package com.codesphere.user_service.application.service.oauth;

import com.codesphere.user_service.application.dto.request.oauth.OAuthLoginRequest;
import com.codesphere.user_service.application.dto.response.auth.LoginResponse;
import java.util.UUID;

public interface OAuthService {
    LoginResponse loginWithGoogle(OAuthLoginRequest request, String ipAddress);
    LoginResponse signupWithGoogle(OAuthLoginRequest request, String ipAddress);
    LoginResponse loginWithFacebook(OAuthLoginRequest request, String ipAddress);
    LoginResponse loginWithApple(OAuthLoginRequest request, String ipAddress);
    void linkOAuthAccount(UUID userId, String userType, String provider, String providerId);
    void unlinkOAuthAccount(UUID userId, String userType, String provider);
}
