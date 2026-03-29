package com.codesphere.user_service.application.service.verification.impl;

import com.codesphere.user_service.application.service.verification.VerificationService;
import com.codesphere.user_service.domain.common.AccountStatus;
import com.codesphere.user_service.domain.common.UserType;
import com.codesphere.user_service.domain.user.entity.Customer;
import com.codesphere.user_service.domain.user.entity.Merchant;
import com.codesphere.user_service.domain.user.repository.CustomerRepository;
import com.codesphere.user_service.domain.user.repository.MerchantRepository;
import com.codesphere.user_service.infrastructure.mybatis.mapper.CustomerReadMapper;
import com.codesphere.user_service.infrastructure.mybatis.mapper.MerchantReadMapper;
import com.codesphere.user_service.infrastructure.notification.NotificationService;
import com.codesphere.user_service.shared.exception.ResourceNotFoundException;
import com.codesphere.user_service.shared.exception.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementation of verification service for email and phone verification.
 * Handles verification for both customers and merchants.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VerificationServiceImpl implements VerificationService {
    
    private final CustomerRepository customerRepository;
    private final MerchantRepository merchantRepository;
    private final CustomerReadMapper customerReadMapper;
    private final MerchantReadMapper merchantReadMapper;
    private final NotificationService notificationService;
    
    // In-memory store for email verification tokens (in production, use Redis)
    // Format: token -> userId:userType
    private final Map<String, VerificationTokenInfo> emailTokens = new ConcurrentHashMap<>();
    
    private static final int OTP_LENGTH = 6;
    private static final int OTP_EXPIRY_MINUTES = 10;
    private static final int EMAIL_TOKEN_EXPIRY_HOURS = 24;
    private static final Random random = new Random();
    
    @Override
    @Transactional
    public void sendEmailVerification(UUID userId, String userType) {
        if (UserType.CUSTOMER.name().equals(userType)) {
            Customer customer = getCustomer(userId);
            sendEmailVerification(customer);
        } else if (UserType.MERCHANT.name().equals(userType)) {
            Merchant merchant = getMerchant(userId);
            sendEmailVerification(merchant);
        } else {
            throw new IllegalArgumentException("Invalid user type: " + userType);
        }
    }

    @Override
    @Transactional
    public void sendEmailVerification(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null");
        }
        
        if (Boolean.TRUE.equals(customer.getEmailVerified())) {
            log.info("Email already verified for customer {}", customer.getId());
            return;
        }
        
        UUID userId = customer.getId();
        String token = generateEmailVerificationToken();
        emailTokens.put(token, new VerificationTokenInfo(userId, UserType.CUSTOMER.name(), LocalDateTime.now().plusHours(EMAIL_TOKEN_EXPIRY_HOURS)));
        
        customer.setEmailVerificationToken(token);
        customerRepository.save(customer);
        
        notificationService.sendEmailVerification(
                customer.getEmail(),
                customer.getFirstName() + " " + customer.getLastName(),
                token
        );
        
        log.info("Email verification token sent to customer {}", userId);
    }

    @Override
    @Transactional
    public void sendEmailVerification(Merchant merchant) {
        if (merchant == null) {
            throw new IllegalArgumentException("Merchant cannot be null");
        }
        
        if (merchant.getEmailVerified()) {
            log.info("Email already verified for merchant {}", merchant.getId());
            return;
        }
        
        UUID userId = merchant.getId();
        String token = generateEmailVerificationToken();
        emailTokens.put(token, new VerificationTokenInfo(userId, UserType.MERCHANT.name(), LocalDateTime.now().plusHours(EMAIL_TOKEN_EXPIRY_HOURS)));
        
        merchant.setEmailVerificationToken(token);
        merchantRepository.save(merchant);
        
        notificationService.sendEmailVerification(
                merchant.getEmail(),
                merchant.getFirstName() + " " + merchant.getLastName(),
                token
        );
        
        log.info("Email verification token sent to merchant {}", userId);
    }
    
    @Override
    @Transactional
    public boolean verifyEmail(String token) {
        VerificationTokenInfo tokenInfo = emailTokens.get(token);
        if (tokenInfo == null) {
            log.warn("Invalid email verification token: {}", token);
            throw new UnauthorizedException("Invalid or expired verification token");
        }
        
        if (tokenInfo.expiryTime.isBefore(LocalDateTime.now())) {
            emailTokens.remove(token);
            log.warn("Expired email verification token: {}", token);
            throw new UnauthorizedException("Verification token has expired");
        }
        
        UUID userId = tokenInfo.userId;
        String userType = tokenInfo.userType;
        
        if (UserType.CUSTOMER.name().equals(userType)) {
            Customer customer = getCustomer(userId);
            if (!token.equals(customer.getEmailVerificationToken())) {
                throw new UnauthorizedException("Invalid verification token");
            }
            
            customer.setEmailVerified(true);
            customer.setEmailVerificationToken(null);
            checkAndActivateAccount(customer);
            customerRepository.save(customer);
            
            emailTokens.remove(token);
            log.info("Email verified for customer {}", userId);
            return true;
        } else if (UserType.MERCHANT.name().equals(userType)) {
            Merchant merchant = getMerchant(userId);
            if (!token.equals(merchant.getEmailVerificationToken())) {
                throw new UnauthorizedException("Invalid verification token");
            }
            
            merchant.setEmailVerified(true);
            merchant.setEmailVerificationToken(null);
            checkAndActivateMerchantAccount(merchant);
            merchantRepository.save(merchant);
            
            emailTokens.remove(token);
            log.info("Email verified for merchant {}", userId);
            return true;
        }
        
        return false;
    }
    
    @Override
    @Transactional
    public void sendPhoneVerificationOtp(UUID userId, String userType) {
        if (UserType.CUSTOMER.name().equals(userType)) {
            Customer customer = getCustomer(userId);
            sendPhoneVerificationOtp(customer);
        } else if (UserType.MERCHANT.name().equals(userType)) {
            Merchant merchant = getMerchant(userId);
            sendPhoneVerificationOtp(merchant);
        } else {
            throw new IllegalArgumentException("Invalid user type: " + userType);
        }
    }

    @Override
    @Transactional
    public void sendPhoneVerificationOtp(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null");
        }
        
        if (customer.getPhoneVerified()) {
            log.info("Phone already verified for customer {}", customer.getId());
            return;
        }
        
        String otp = generateOtp();
        LocalDateTime expiryTime = LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES);
        
        customer.setPhoneVerificationOtp(otp);
        customer.setPhoneVerificationOtpExpiry(expiryTime);
        customerRepository.save(customer);
        
        notificationService.sendPhoneVerificationOtp(customer.getPhone(), otp);
        log.info("Phone verification OTP sent to customer {}", customer.getId());
    }

    @Override
    @Transactional
    public void sendPhoneVerificationOtp(Merchant merchant) {
        if (merchant == null) {
            throw new IllegalArgumentException("Merchant cannot be null");
        }
        
        if (merchant.getPhoneVerified()) {
            log.info("Phone already verified for merchant {}", merchant.getId());
            return;
        }
        
        String otp = generateOtp();
        LocalDateTime expiryTime = LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES);
        
        merchant.setPhoneVerificationOtp(otp);
        merchant.setPhoneVerificationOtpExpiry(expiryTime);
        merchantRepository.save(merchant);
        
        notificationService.sendPhoneVerificationOtp(merchant.getPhone(), otp);
        log.info("Phone verification OTP sent to merchant {}", merchant.getId());
    }
    
    @Override
    @Transactional
    public boolean verifyPhone(UUID userId, String userType, String otp) {
        if (UserType.CUSTOMER.name().equals(userType)) {
            Customer customer = getCustomer(userId);
            
            if (customer.getPhoneVerificationOtp() == null || 
                customer.getPhoneVerificationOtpExpiry() == null) {
                throw new UnauthorizedException("No OTP found. Please request a new OTP.");
            }
            
            if (customer.getPhoneVerificationOtpExpiry().isBefore(LocalDateTime.now())) {
                customer.setPhoneVerificationOtp(null);
                customer.setPhoneVerificationOtpExpiry(null);
                customerRepository.save(customer);
                throw new UnauthorizedException("OTP has expired. Please request a new OTP.");
            }
            
            if (!customer.getPhoneVerificationOtp().equals(otp)) {
                throw new UnauthorizedException("Invalid OTP");
            }
            
            customer.setPhoneVerified(true);
            customer.setPhoneVerificationOtp(null);
            customer.setPhoneVerificationOtpExpiry(null);
            checkAndActivateAccount(customer);
            customerRepository.save(customer);
            
            log.info("Phone verified for customer {}", userId);
            return true;
        } else if (UserType.MERCHANT.name().equals(userType)) {
            Merchant merchant = getMerchant(userId);
            
            if (merchant.getPhoneVerificationOtp() == null || 
                merchant.getPhoneVerificationOtpExpiry() == null) {
                throw new UnauthorizedException("No OTP found. Please request a new OTP.");
            }
            
            if (merchant.getPhoneVerificationOtpExpiry().isBefore(LocalDateTime.now())) {
                merchant.setPhoneVerificationOtp(null);
                merchant.setPhoneVerificationOtpExpiry(null);
                merchantRepository.save(merchant);
                throw new UnauthorizedException("OTP has expired. Please request a new OTP.");
            }
            
            if (!merchant.getPhoneVerificationOtp().equals(otp)) {
                throw new UnauthorizedException("Invalid OTP");
            }
            
            merchant.setPhoneVerified(true);
            merchant.setPhoneVerificationOtp(null);
            merchant.setPhoneVerificationOtpExpiry(null);
            checkAndActivateMerchantAccount(merchant);
            merchantRepository.save(merchant);
            
            log.info("Phone verified for merchant {}", userId);
            return true;
        }
        
        return false;
    }
    
    @Override
    @Transactional
    public void resendEmailVerification(UUID userId, String userType) {
        sendEmailVerification(userId, userType);
    }
    
    @Override
    @Transactional
    public void resendPhoneVerificationOtp(UUID userId, String userType) {
        sendPhoneVerificationOtp(userId, userType);
    }
    
    private Customer getCustomer(UUID userId) {
        Optional<Customer> customer = Optional.ofNullable(customerReadMapper.findById(userId));
        return customer.orElseThrow(() -> new ResourceNotFoundException("Customer", userId.toString()));
    }
    
    private Merchant getMerchant(UUID userId) {
        Optional<Merchant> merchant = Optional.ofNullable(merchantReadMapper.findById(userId));
        return merchant.orElseThrow(() -> new ResourceNotFoundException("Merchant", userId.toString()));
    }
    
    private String generateEmailVerificationToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }
    
    private String generateOtp() {
        return String.format("%0" + OTP_LENGTH + "d", random.nextInt((int) Math.pow(10, OTP_LENGTH)));
    }
    
    /**
     * Activate customer account if both email and phone are verified.
     */
    private void checkAndActivateAccount(Customer customer) {
        if (customer.getEmailVerified() && customer.getPhoneVerified() && 
            customer.getStatus() == AccountStatus.PENDING_VERIFICATION) {
            customer.setStatus(AccountStatus.ACTIVE);
            log.info("Customer account {} activated after verification", customer.getId());
        }
    }
    
    /**
     * Activate merchant account if email and phone are verified.
     * Note: KYC verification is separate and handled by admin.
     */
    private void checkAndActivateMerchantAccount(Merchant merchant) {
        if (merchant.getEmailVerified() && merchant.getPhoneVerified() && 
            merchant.getStatus() == AccountStatus.PENDING_VERIFICATION) {
            // Merchant account can be activated even if KYC is pending
            // KYC verification is a separate process
            merchant.setStatus(AccountStatus.ACTIVE);
            log.info("Merchant account {} activated after email/phone verification", merchant.getId());
        }
    }
    
    /**
     * Internal class to store verification token information.
     */
    private static class VerificationTokenInfo {
        final UUID userId;
        final String userType;
        final LocalDateTime expiryTime;
        
        VerificationTokenInfo(UUID userId, String userType, LocalDateTime expiryTime) {
            this.userId = userId;
            this.userType = userType;
            this.expiryTime = expiryTime;
        }
    }
}

