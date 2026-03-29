package com.codesphere.user_service.application.service.mfa.impl;

import com.codesphere.user_service.application.dto.response.mfa.MfaSetupResponse;
import com.codesphere.user_service.application.dto.request.mfa.MfaVerifyRequest;
import com.codesphere.user_service.domain.common.UserType;
import com.codesphere.user_service.domain.user.entity.Customer;
import com.codesphere.user_service.domain.user.entity.Merchant;
import com.codesphere.user_service.shared.exception.ResourceNotFoundException;
import com.codesphere.user_service.domain.user.repository.CustomerRepository;
import com.codesphere.user_service.infrastructure.mybatis.mapper.CustomerReadMapper;
import com.codesphere.user_service.infrastructure.mybatis.mapper.MerchantReadMapper;
import com.codesphere.user_service.application.service.mfa.MfaService;
import dev.samstevens.totp.code.CodeVerifier;
import dev.samstevens.totp.code.HashingAlgorithm;
import dev.samstevens.totp.exceptions.QrGenerationException;
import dev.samstevens.totp.qr.QrData;
import dev.samstevens.totp.qr.QrGenerator;
import dev.samstevens.totp.secret.SecretGenerator;
import dev.samstevens.totp.util.Utils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MfaServiceImpl implements MfaService {
    private final CustomerRepository customerRepository;
    private final CustomerReadMapper customerReadMapper;
    private final MerchantReadMapper merchantReadMapper;
    private final SecretGenerator secretGenerator;
    private final QrGenerator qrGenerator;
    private final CodeVerifier codeVerifier;

    @Override
    public MfaSetupResponse setupMfa(UUID userId, String userType) {
        String secret = secretGenerator.generate();

        String qrCodeData;
        try {
            QrData data = new QrData.Builder()
                    .label(getUserEmail(userId, userType))
                    .secret(secret)
                    .issuer("Ecommerce Platform")
                    .algorithm(HashingAlgorithm.SHA1)
                    .digits(6)
                    .period(30)
                    .build();

            qrCodeData = Utils.getDataUriForImage(
                    qrGenerator.generate(data),
                    qrGenerator.getImageMimeType()
            );
        } catch (QrGenerationException e) {
            log.error("Error generating QR code for user {}: {}", userId, e.getMessage(), e);
            throw new RuntimeException("Failed to generate QR code", e);
        }

        return MfaSetupResponse.builder()
                .secret(secret)
                .qrCodeData(qrCodeData)
                .build();
    }

    @Override
    public boolean verifyMfa(UUID userId, String userType, MfaVerifyRequest request) {
        String secret = getUserMfaSecret(userId, userType);
        if (secret == null) {
            return false;
        }
        return codeVerifier.isValidCode(secret, request.getCode());
    }

    @Override
    @Transactional
    public void enableMfa(UUID userId, String userType) {
        if (UserType.CUSTOMER.name().equals(userType)) {
            Customer customer = getCustomer(userId);
            customer.setMfaEnabled(true);
            customerRepository.save(customer);
        } else if (UserType.MERCHANT.name().equals(userType)) {
            // Merchant doesn't have MFA fields, so we'll skip for now
            throw new UnsupportedOperationException("MFA not supported for merchants");
        }
    }

    @Override
    @Transactional
    public void disableMfa(UUID userId, String userType) {
        if (UserType.CUSTOMER.name().equals(userType)) {
            Customer customer = getCustomer(userId);
            customer.setMfaEnabled(false);
            customer.setMfaSecret(null);
            customerRepository.save(customer);
        } else if (UserType.MERCHANT.name().equals(userType)) {
            // Merchant doesn't have MFA fields, so we'll skip for now
            throw new UnsupportedOperationException("MFA not supported for merchants");
        }
    }

    @Override
    public List<String> generateBackupCodes(UUID userId, String userType) {
        List<String> backupCodes = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            backupCodes.add(generateRandomCode());
        }
        
        if (UserType.CUSTOMER.name().equals(userType)) {
            Customer customer = getCustomer(userId);
            // In a real implementation, you would store these codes securely
            customer.setMfaBackupCodes(String.join(",", backupCodes));
            customerRepository.save(customer);
        } else if (UserType.MERCHANT.name().equals(userType)) {
            // Merchant doesn't have MFA fields, so we'll skip for now
            throw new UnsupportedOperationException("MFA not supported for merchants");
        }
        
        return backupCodes;
    }

    @Override
    public boolean verifyBackupCode(UUID userId, String userType, String backupCode) {
        if (UserType.CUSTOMER.name().equals(userType)) {
            Customer customer = getCustomer(userId);
            
            if (customer.getMfaBackupCodes() == null) {
                return false;
            }
            
            String[] backupCodes = customer.getMfaBackupCodes().split(",");
            for (String code : backupCodes) {
                if (code.equals(backupCode)) {
                    return true;
                }
            }
            return false;
        } else if (UserType.MERCHANT.name().equals(userType)) {
            // Merchant doesn't have MFA fields, so we'll skip for now
            throw new UnsupportedOperationException("MFA not supported for merchants");
        }
        
        return false;
    }

    private String getUserEmail(UUID userId, String userType) {
        if (UserType.CUSTOMER.name().equals(userType)) {
            Customer customer = getCustomer(userId);
            return customer.getEmail();
        } else if (UserType.MERCHANT.name().equals(userType)) {
            Merchant merchant = getMerchant(userId);
            return merchant.getEmail();
        }
        throw new ResourceNotFoundException("User", userId.toString());
    }

    private String getUserMfaSecret(UUID userId, String userType) {
        if (UserType.CUSTOMER.name().equals(userType)) {
            Customer customer = getCustomer(userId);
            return customer.getMfaSecret();
        } else if (UserType.MERCHANT.name().equals(userType)) {
            // Merchant doesn't have MFA fields
            return null;
        }
        throw new ResourceNotFoundException("User", userId.toString());
    }

    private String generateRandomCode() {
        StringBuilder code = new StringBuilder();
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        for (int i = 0; i < 8; i++) {
            code.append(characters.charAt((int) (Math.random() * characters.length())));
        }
        return code.toString();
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
}