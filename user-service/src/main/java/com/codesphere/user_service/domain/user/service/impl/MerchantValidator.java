package com.codesphere.user_service.domain.user.service.impl;

import com.codesphere.user_service.application.dto.request.auth.MerchantRegistrationRequest;
import com.codesphere.user_service.shared.exception.ConflictException;
import com.codesphere.user_service.domain.user.service.UserValidator;
import com.codesphere.user_service.infrastructure.mybatis.mapper.MerchantReadMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MerchantValidator implements UserValidator<MerchantRegistrationRequest> {
    private final MerchantReadMapper merchantReadMapper;

    @Override
    public void validateRegistration(MerchantRegistrationRequest request) {
        validateEmailUniqueness(request.email());
        validatePhoneUniqueness(request.phone());
        validateTaxIdUniqueness(request.taxId());
    }

    @Override
    public void validateEmailUniqueness(String email) {
        if (merchantReadMapper.existsByEmail(email.toLowerCase())) {
            throw new ConflictException("Email already registered");
        }
    }

    @Override
    public void validatePhoneUniqueness(String phone) {
        if (merchantReadMapper.existsByPhone(phone)) {
            throw new ConflictException("Phone number already registered");
        }
    }

    private void validateTaxIdUniqueness(String taxId) {
        if (merchantReadMapper.existsByTaxId(taxId)) {
            throw new ConflictException("Tax ID already registered");
        }
    }
}

