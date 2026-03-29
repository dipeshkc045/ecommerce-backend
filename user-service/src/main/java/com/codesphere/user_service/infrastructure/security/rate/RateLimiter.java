package com.codesphere.user_service.infrastructure.security.rate;

public interface RateLimiter {
    boolean isLoginAllowed(String identifier);
    boolean isRegistrationAllowed(String identifier);
    void recordLoginAttempt(String identifier, boolean success);
    void recordRegistrationAttempt(String identifier);
    long getRemainingLoginAttempts(String identifier);
}

