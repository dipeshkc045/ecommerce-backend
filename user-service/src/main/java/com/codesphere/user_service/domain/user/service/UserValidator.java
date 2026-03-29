package com.codesphere.user_service.domain.user.service;

public interface UserValidator<T> {
    void validateRegistration(T request);
    void validateEmailUniqueness(String email);
    void validatePhoneUniqueness(String phone);
}

