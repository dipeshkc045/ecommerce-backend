package com.codesphere.user_service.application.service.profile.impl;

import com.codesphere.user_service.domain.common.AccountStatus;
import com.codesphere.user_service.domain.common.UserType;
import com.codesphere.user_service.application.dto.response.profile.ProfileResponse;
import com.codesphere.user_service.application.dto.request.profile.ProfileUpdateRequest;
import com.codesphere.user_service.domain.user.entity.Customer;
import com.codesphere.user_service.domain.user.entity.Merchant;
import com.codesphere.user_service.shared.exception.ResourceNotFoundException;
import com.codesphere.user_service.domain.user.repository.CustomerRepository;
import com.codesphere.user_service.domain.user.repository.MerchantRepository;
import com.codesphere.user_service.infrastructure.mybatis.mapper.CustomerReadMapper;
import com.codesphere.user_service.infrastructure.mybatis.mapper.MerchantReadMapper;
import com.codesphere.user_service.application.service.profile.ProfileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {
    private final CustomerRepository customerRepository;
    private final MerchantRepository merchantRepository;
    private final CustomerReadMapper customerReadMapper;
    private final MerchantReadMapper merchantReadMapper;
    private static final String DELETED_CONSTRAINT = "delete_";
    @Override
    public ProfileResponse getProfile(UUID userId, String userType) {
        if (UserType.CUSTOMER.name().equals(userType)) {
            Customer customer = getCustomer(userId);
            return mapToProfileResponse(customer);
        } else {
            Merchant merchant = getMerchant(userId);
            return mapToProfileResponse(merchant);
        }
    }

    @Override
    @Transactional
    @SuppressWarnings("null")
    public ProfileResponse updateProfile(UUID userId, String userType, ProfileUpdateRequest request) {
        if (UserType.CUSTOMER.name().equals(userType)) {
            Customer customer = getCustomer(userId);
            updateCustomerProfile(customer, request);
            customer = customerRepository.save(customer);
            return mapToProfileResponse(customer);
        } else {
            Merchant merchant = getMerchant(userId);
            updateMerchantProfile(merchant, request);
            merchant = merchantRepository.save(merchant);
            return mapToProfileResponse(merchant);
        }
    }

    @Override
    @Transactional
    public void updateProfilePicture(UUID userId, String userType, String pictureUrl) {
        if (UserType.CUSTOMER.name().equals(userType)) {
            Customer customer = getCustomer(userId);
            customer.setProfilePictureUrl(pictureUrl);
            customerRepository.save(customer);
        } else {
            // Merchant profile picture logic if needed
        }
    }

    @Override
    @Transactional
    public void deactivateAccount(UUID userId, String userType, String reason) {
        if (UserType.CUSTOMER.name().equals(userType)) {
            Customer customer = getCustomer(userId);
            customer.setStatus(AccountStatus.DEACTIVATED);
            customer.setDeactivatedAt(LocalDateTime.now());
            customer.setDeactivationReason(reason);
            customerRepository.save(customer);
        } else {
            Merchant merchant = getMerchant(userId);
            merchant.setStatus(AccountStatus.DEACTIVATED);
            merchantRepository.save(merchant);
        }
    }

    @Override
    @Transactional
    public void deleteAccount(UUID userId, String userType) {
        if (UserType.CUSTOMER.name().equals(userType)) {
            Customer customer = getCustomer(userId);
            customer.setDeleted(true);
            customer.setDeletedAt(LocalDateTime.now());
            customer.setEmail(DELETED_CONSTRAINT + customer.getEmail());
            customer.setPhone(DELETED_CONSTRAINT + customer.getPhone());
            customerRepository.save(customer);
        } else {
            Merchant merchant = getMerchant(userId);
            merchant.setEmail(DELETED_CONSTRAINT + merchant.getEmail());
            merchant.setPhone(DELETED_CONSTRAINT + merchant.getPhone());
            merchantRepository.save(merchant);
        }
    }

    private Customer getCustomer(UUID userId) {
        Customer customer = customerReadMapper.findById(userId);
        if (customer == null) {
            throw new ResourceNotFoundException(UserType.CUSTOMER.name(), userId.toString());
        }
        return customer;
    }

    private Merchant getMerchant(UUID userId) {
        Merchant merchant = merchantReadMapper.findById(userId);
        if (merchant == null) {
            throw new ResourceNotFoundException(UserType.MERCHANT.name(), userId.toString());
        }
        return merchant;
    }

    private void updateCustomerProfile(Customer customer, ProfileUpdateRequest request) {
        if (request.firstName() != null) customer.setFirstName(request.firstName());
        if (request.lastName() != null) customer.setLastName(request.lastName());
        if (request.dateOfBirth() != null) customer.setDateOfBirth(request.dateOfBirth());
        if (request.gender() != null) customer.setGender(request.gender());
        if (request.preferredLanguage() != null) customer.setPreferredLanguage(request.preferredLanguage());
        if (request.preferredCurrency() != null) customer.setPreferredCurrency(request.preferredCurrency());
        if (request.timezone() != null) customer.setTimezone(request.timezone());
    }

    private void updateMerchantProfile(Merchant merchant, ProfileUpdateRequest request) {
        if (request.firstName() != null) merchant.setFirstName(request.firstName());
        if (request.lastName() != null) merchant.setLastName(request.lastName());
    }

    private ProfileResponse mapToProfileResponse(Customer customer) {
        return ProfileResponse.builder()
                .userId(customer.getId())
                .email(customer.getEmail())
                .phone(customer.getPhone())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .dateOfBirth(customer.getDateOfBirth())
                .gender(customer.getGender())
                .profilePictureUrl(customer.getProfilePictureUrl())
                .preferredLanguage(customer.getPreferredLanguage())
                .preferredCurrency(customer.getPreferredCurrency())
                .timezone(customer.getTimezone())
                .emailVerified(customer.getEmailVerified())
                .phoneVerified(customer.getPhoneVerified())
                .status(customer.getStatus().name())
                .createdAt(customer.getCreatedAt())
                .lastLoginAt(customer.getLastLoginAt())
                .build();
    }

    private ProfileResponse mapToProfileResponse(Merchant merchant) {
        return ProfileResponse.builder()
                .userId(merchant.getId())
                .email(merchant.getEmail())
                .phone(merchant.getPhone())
                .firstName(merchant.getFirstName())
                .lastName(merchant.getLastName())
                .emailVerified(merchant.getEmailVerified())
                .phoneVerified(merchant.getPhoneVerified())
                .status(merchant.getStatus().name())
                .createdAt(merchant.getCreatedAt())
                .lastLoginAt(merchant.getLastLoginAt())
                .build();
    }
}

