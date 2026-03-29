package com.codesphere.user_service.application.service.password.impl;

import com.codesphere.user_service.domain.common.UserType;
import com.codesphere.user_service.application.dto.request.password.ForgotPasswordRequest;
import com.codesphere.user_service.application.dto.request.password.PasswordChangeRequest;
import com.codesphere.user_service.application.dto.request.password.PasswordResetRequest;
import com.codesphere.user_service.domain.user.entity.Customer;
import com.codesphere.user_service.domain.user.entity.Merchant;
import com.codesphere.user_service.shared.exception.BadRequestException;
import com.codesphere.user_service.shared.exception.ResourceNotFoundException;
import com.codesphere.user_service.shared.exception.UnauthorizedException;
import com.codesphere.user_service.domain.user.repository.CustomerRepository;
import com.codesphere.user_service.domain.user.repository.MerchantRepository;
import com.codesphere.user_service.application.service.password.PasswordManagementService;
import com.codesphere.user_service.infrastructure.mybatis.mapper.CustomerReadMapper;
import com.codesphere.user_service.infrastructure.mybatis.mapper.MerchantReadMapper;
import com.codesphere.user_service.infrastructure.security.encoder.PasswordEncoder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class PasswordManagementServiceImpl implements PasswordManagementService {
    private final CustomerRepository customerRepository;
    private final MerchantRepository merchantRepository;
    private final CustomerReadMapper customerReadMapper;
    private final MerchantReadMapper merchantReadMapper;
    private final PasswordEncoder passwordEncoder;
    
    // In-memory store for reset tokens (in production, use Redis or database)
    // Using ConcurrentHashMap for thread-safety
    private final Map<String, PasswordResetToken> resetTokens = new ConcurrentHashMap<>();

    @Override
    @Transactional
    public void changePassword(UUID userId, String userType, PasswordChangeRequest request) {
        if (!passwordEncoder.verify(request.getCurrentPassword(), getUserPasswordHash(userId, userType))) {
            throw new UnauthorizedException("Current password is incorrect");
        }

        String newPasswordHash = passwordEncoder.hash(request.getNewPassword());
        updateUserPassword(userId, userType, newPasswordHash);
    }

    @Override
    public void requestPasswordReset(ForgotPasswordRequest request) {
        Object user = findUserByEmail(request.email(), request.userType());
        if (user == null) {
            // We don't reveal if the email exists or not for security reasons
            return;
        }

        // Generate reset token
        String token = UUID.randomUUID().toString();
        LocalDateTime expiryTime = LocalDateTime.now().plusHours(1); // Token expires in 1 hour
        
        resetTokens.put(token, new PasswordResetToken(getUserId(user, UserType.valueOf(request.userType())), UserType.valueOf(request.userType()), expiryTime));
        
        // In a real implementation, you would send an email with the reset link
        log.info("Password reset token generated for user {}: {}", request.email(), token);
    }

    @Override
    @Transactional
    public void resetPassword(PasswordResetRequest request) {
        if (!validateResetToken(request.getToken())) {
            throw new BadRequestException("Invalid or expired reset token");
        }

        PasswordResetToken resetToken = resetTokens.get(request.getToken());
        if (resetToken.getExpiryTime().isBefore(LocalDateTime.now())) {
            resetTokens.remove(request.getToken());
            throw new BadRequestException("Reset token has expired");
        }

        String newPasswordHash = passwordEncoder.hash(request.getNewPassword());
        updateUserPassword(resetToken.getUserId(), resetToken.getUserType().name(), newPasswordHash);
        
        // Remove the used token
        resetTokens.remove(request.getToken());
    }

    @Override
    public boolean validateResetToken(String token) {
        if (!resetTokens.containsKey(token)) {
            return false;
        }

        PasswordResetToken resetToken = resetTokens.get(token);
        return resetToken.getExpiryTime().isAfter(LocalDateTime.now());
    }

    private String getUserPasswordHash(UUID userId, String userType) {
        if (UserType.CUSTOMER.name().equals(userType)) {
            Customer customer = getCustomer(userId);
            return customer.getPasswordHash();
        } else if (UserType.MERCHANT.name().equals(userType)) {
            Merchant merchant = getMerchant(userId);
            return merchant.getPasswordHash();
        }
        throw new ResourceNotFoundException("User", userId.toString());
    }

    private UUID getUserId(Object user, UserType userType) {
        if (userType == UserType.CUSTOMER) {
            return ((Customer) user).getId();
        } else {
            return ((Merchant) user).getId();
        }
    }

    private Object findUserByEmail(String email, String userType) {
        if (UserType.CUSTOMER.name().equals(userType)) {
            return customerReadMapper.findByEmail(email.toLowerCase());
        } else if (UserType.MERCHANT.name().equals(userType)) {
            return merchantReadMapper.findByEmail(email.toLowerCase());
        }
        return null;
    }

    private void updateUserPassword(UUID userId, String userType, String newPasswordHash) {
        if (UserType.CUSTOMER.name().equals(userType)) {
            Customer customer = getCustomer(userId);
            customer.setPasswordHash(newPasswordHash);
            customerRepository.save(customer);
        } else if (UserType.MERCHANT.name().equals(userType)) {
            Merchant merchant = getMerchant(userId);
            merchant.setPasswordHash(newPasswordHash);
            merchantRepository.save(merchant);
        }
    }

    // Helper class for storing reset tokens
    private static class PasswordResetToken {
        private final UUID userId;
        private final UserType userType;
        private final LocalDateTime expiryTime;

        public PasswordResetToken(UUID userId, UserType userType, LocalDateTime expiryTime) {
            this.userId = userId;
            this.userType = userType;
            this.expiryTime = expiryTime;
        }

        public UUID getUserId() {
            return userId;
        }

        public UserType getUserType() {
            return userType;
        }

        public LocalDateTime getExpiryTime() {
            return expiryTime;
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
}