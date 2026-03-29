package com.codesphere.user_service.application.service.auth;

import com.codesphere.user_service.application.dto.response.auth.RegistrationResponse;

public interface RegistrationService<T> {
    RegistrationResponse register(T request);
}

