package com.codesphere.user_service.application.mapper;

import com.codesphere.user_service.application.dto.response.auth.LoginResponse;
import com.codesphere.user_service.application.dto.response.auth.RegistrationResponse;
import com.codesphere.user_service.domain.user.entity.Customer;
import com.codesphere.user_service.domain.user.entity.Merchant;

public interface UserMapper {
    RegistrationResponse toRegistrationResponse(Customer customer);
    RegistrationResponse toRegistrationResponse(Merchant merchant);
    LoginResponse toLoginResponse(Customer customer, String accessToken, boolean requiresVerification);
    LoginResponse toLoginResponse(Merchant merchant, String accessToken, boolean requiresVerification, boolean requiresKyc);
}

