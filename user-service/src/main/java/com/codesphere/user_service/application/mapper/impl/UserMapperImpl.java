package com.codesphere.user_service.application.mapper.impl;

import com.codesphere.user_service.domain.common.UserType;
import com.codesphere.user_service.application.dto.response.auth.LoginResponse;
import com.codesphere.user_service.application.dto.response.auth.RegistrationResponse;
import com.codesphere.user_service.domain.user.entity.Customer;
import com.codesphere.user_service.domain.user.entity.Merchant;
import com.codesphere.user_service.application.mapper.UserMapper;
import org.springframework.stereotype.Component;

@Component
public class UserMapperImpl implements UserMapper {

    @Override
    public RegistrationResponse toRegistrationResponse(Customer customer) {
        return new RegistrationResponse(
                customer.getId(),
                customer.getEmail(),
                UserType.CUSTOMER,
                customer.getStatus().name(),
                "Registration successful. Please verify your email and phone.",
                true, // requiresEmailVerification
                true, // requiresPhoneVerification
                false // requiresKycVerification
        );
    }

    @Override
    public RegistrationResponse toRegistrationResponse(Merchant merchant) {
        return new RegistrationResponse(
                merchant.getId(),
                merchant.getEmail(),
                UserType.MERCHANT,
                merchant.getStatus().name(),
                "Registration successful. Please verify your email, phone, and complete KYC verification.",
                true, // requiresEmailVerification
                true, // requiresPhoneVerification
                true // requiresKycVerification
        );
    }

    @Override
    public LoginResponse toLoginResponse(Customer customer, String accessToken, boolean requiresVerification) {
        return new LoginResponse(
                customer.getId(),
                customer.getEmail(),
                UserType.CUSTOMER,
                accessToken,
                null, // refreshToken
                "Bearer",
                3600L,
                requiresVerification,
                false // requiresKycVerification
        );
    }

    @Override
    public LoginResponse toLoginResponse(Merchant merchant, String accessToken, boolean requiresVerification,
            boolean requiresKyc) {
        return new LoginResponse(
                merchant.getId(),
                merchant.getEmail(),
                UserType.MERCHANT,
                accessToken,
                null, // refreshToken
                "Bearer",
                3600L,
                requiresVerification,
                requiresKyc);
    }
}
