package com.codesphere.user_service.application.service.auth;

import com.codesphere.user_service.application.dto.response.auth.LoginResponse;

public interface AuthenticationService {
    LoginResponse authenticate(String emailOrPhone, String password, String ipAddress);
}

