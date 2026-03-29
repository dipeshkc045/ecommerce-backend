package com.codesphere.user_service.domain.user.service.impl;

import com.codesphere.user_service.application.dto.request.auth.CustomerRegistrationRequest;
import com.codesphere.user_service.shared.exception.ConflictException;
import com.codesphere.user_service.domain.user.service.UserValidator;
import com.codesphere.user_service.infrastructure.mybatis.mapper.CustomerReadMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CustomerValidator implements UserValidator<CustomerRegistrationRequest> {
    private final CustomerReadMapper customerReadMapper;

    @Override
    public void validateRegistration(CustomerRegistrationRequest request) {
        validateEmailUniqueness(request.email());
        validatePhoneUniqueness(request.phone());
    }

    @Override
    public void validateEmailUniqueness(String email) {
        if (customerReadMapper.existsByEmail(email.toLowerCase())) {
            throw new ConflictException("Email already registered");
        }
    }

    @Override
    public void validatePhoneUniqueness(String phone) {
        if (customerReadMapper.existsByPhone(phone)) {
            throw new ConflictException("Phone number already registered");
        }
    }
}
