package com.codesphere.user_service.application.service.auth.impl;

import com.codesphere.user_service.domain.common.AccountStatus;
import com.codesphere.user_service.domain.common.KycStatus;
import com.codesphere.user_service.domain.common.UserType;
import com.codesphere.user_service.application.dto.response.auth.LoginResponse;
import com.codesphere.user_service.application.dto.request.auth.MerchantRegistrationRequest;
import com.codesphere.user_service.application.dto.response.auth.RegistrationResponse;
import com.codesphere.user_service.domain.user.entity.Merchant;
import com.codesphere.user_service.shared.exception.BadRequestException;
import com.codesphere.user_service.shared.exception.UnauthorizedException;
import com.codesphere.user_service.domain.user.repository.MerchantRepository;
import com.codesphere.user_service.application.service.auth.AuthenticationService;
import com.codesphere.user_service.application.service.auth.RegistrationService;
import com.codesphere.user_service.domain.user.service.AccountStatusChecker;
import com.codesphere.user_service.infrastructure.security.encoder.PasswordEncoder;
import com.codesphere.user_service.infrastructure.keycloak.IdentityProviderService;
import com.codesphere.user_service.infrastructure.mybatis.mapper.MerchantReadMapper;
import com.codesphere.user_service.infrastructure.event.EventPublisherService;
import com.codesphere.user_service.infrastructure.security.rate.RateLimiter;
import com.codesphere.user_service.application.service.verification.VerificationService;
import org.springframework.beans.factory.annotation.Qualifier;
import com.codesphere.user_service.application.mapper.UserMapper;
import com.codesphere.user_service.domain.user.service.impl.MerchantValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
public class MerchantRegistrationService
        implements RegistrationService<MerchantRegistrationRequest>, AuthenticationService {
    private final MerchantRepository merchantRepository;
    private final PasswordEncoder passwordEncoder;
    private final IdentityProviderService identityProviderService;
    private final EventPublisherService eventPublisherService;
    private final RateLimiter rateLimiter;
    private final MerchantValidator validator;
    private final AccountStatusChecker accountStatusChecker;
    private final UserMapper userMapper;
    private final MerchantReadMapper merchantReadMapper;
    private final VerificationService verificationService;

    public MerchantRegistrationService(
            MerchantRepository merchantRepository,
            PasswordEncoder passwordEncoder,
            IdentityProviderService identityProviderService,
            EventPublisherService eventPublisherService,
            RateLimiter rateLimiter,
            MerchantValidator validator,
            @Qualifier("merchantAccountStatusChecker") AccountStatusChecker accountStatusChecker,
            UserMapper userMapper,
            MerchantReadMapper merchantReadMapper,
            VerificationService verificationService) {
        this.merchantRepository = merchantRepository;
        this.passwordEncoder = passwordEncoder;
        this.identityProviderService = identityProviderService;
        this.eventPublisherService = eventPublisherService;
        this.rateLimiter = rateLimiter;
        this.validator = validator;
        this.accountStatusChecker = accountStatusChecker;
        this.userMapper = userMapper;
        this.merchantReadMapper = merchantReadMapper;
        this.verificationService = verificationService;
    }

    @Override
    @Transactional
    @SuppressWarnings("null")
    public RegistrationResponse register(MerchantRegistrationRequest request) {
        validateRateLimit(request.email());
        validator.validateRegistration(request);

        // Double-check email uniqueness right before creating (race condition
        // protection)
        String email = request.email().toLowerCase();
        if (merchantReadMapper.existsByEmail(email)) {
            throw new com.codesphere.user_service.shared.exception.ConflictException("Email already registered");
        }

        String passwordHash = passwordEncoder.hash(request.password());
        Merchant merchant = buildMerchant(request, passwordHash);

        try {
            createKeycloakUser(merchant, request.password());
        } catch (RuntimeException e) {
            log.error("Failed to create Keycloak user for email {}: {}", email, e.getMessage());
            throw new BadRequestException("Failed to create user account. Please try again later.");
        }

        try {
            merchant = merchantRepository.save(merchant);
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            log.error("Duplicate email detected during save for {}: {}", email, e.getMessage());
            // Note: Keycloak user may have been created, but this is acceptable
            // as the user can be cleaned up manually if needed
            throw new com.codesphere.user_service.shared.exception.ConflictException("Email already registered");
        }

        rateLimiter.recordRegistrationAttempt(request.email());

        eventPublisherService.publishUserRegisteredEvent(
                merchant.getId(), merchant.getEmail(), UserType.MERCHANT.name());

        // Send verification emails/OTPs after successful registration
        // Use the overloaded method that accepts Merchant object directly to avoid DB
        // fetch issues
        try {
            verificationService.sendEmailVerification(merchant);
            verificationService.sendPhoneVerificationOtp(merchant);
        } catch (RuntimeException e) {
            log.error("Failed to send verification emails/OTPs for merchant {}: {}", merchant.getId(), e.getMessage(),
                    e);
            // Don't fail registration if verification email/OTP sending fails
        }

        return userMapper.toRegistrationResponse(merchant);
    }

    @Override
    public LoginResponse authenticate(String emailOrPhone, String password, String ipAddress) {
        validateLoginRateLimit(emailOrPhone);
        Merchant merchant = findMerchant(emailOrPhone);
        verifyPassword(password, merchant, emailOrPhone);
        accountStatusChecker.checkAccountStatus(merchant);
        String accessToken = authenticateWithKeycloak(merchant.getEmail(), password);
        updateLastLogin(merchant, ipAddress);
        rateLimiter.recordLoginAttempt(emailOrPhone, true);
        eventPublisherService.publishUserLoggedInEvent(merchant.getId(), merchant.getEmail(), UserType.MERCHANT.name(),
                ipAddress);
        boolean requiresVerification = !merchant.getEmailVerified() || !merchant.getPhoneVerified();
        boolean requiresKyc = merchant.getKycStatus() != KycStatus.VERIFIED;
        return userMapper.toLoginResponse(merchant, accessToken, requiresVerification, requiresKyc);
    }

    private void validateRateLimit(String email) {
        if (!rateLimiter.isRegistrationAllowed(email)) {
            throw new BadRequestException("Too many registration attempts. Please try again later.");
        }
    }

    private void validateLoginRateLimit(String identifier) {
        if (!rateLimiter.isLoginAllowed(identifier)) {
            long remaining = rateLimiter.getRemainingLoginAttempts(identifier);
            throw new UnauthorizedException(
                    String.format("Too many login attempts. Please try again later. Remaining attempts: %d",
                            remaining));
        }
    }

    private Merchant buildMerchant(MerchantRegistrationRequest request, String passwordHash) {
        Merchant merchant = new Merchant();
        merchant.setEmail(request.email().toLowerCase());
        merchant.setPhone(request.phone());
        merchant.setFirstName(request.firstName());
        merchant.setLastName(request.lastName());
        merchant.setPasswordHash(passwordHash);
        merchant.setBusinessName(request.businessName());
        merchant.setTaxId(request.taxId());
        merchant.setBusinessAddress(request.businessAddress());
        merchant.setBusinessCity(request.businessCity());
        merchant.setBusinessState(request.businessState());
        merchant.setBusinessCountry(request.businessCountry());
        merchant.setBusinessZipCode(request.businessZipCode());
        merchant.setBankAccountNumber(request.bankAccountNumber());
        merchant.setBankName(request.bankName());
        merchant.setBankIfscCode(request.bankIfscCode());
        merchant.setKycStatus(KycStatus.PENDING);
        merchant.setStatus(AccountStatus.PENDING_VERIFICATION);
        merchant.setEmailVerified(false);
        merchant.setPhoneVerified(false);
        return merchant;
    }

    private void createKeycloakUser(Merchant merchant, String password) {
        String keycloakId = identityProviderService.createUser(
                merchant.getEmail(),
                merchant.getFirstName(),
                merchant.getLastName(),
                password,
                UserType.MERCHANT.name());
        merchant.setKeycloakId(keycloakId);
    }

    private Merchant findMerchant(String emailOrPhone) {
        Merchant merchant = merchantReadMapper.findByEmail(emailOrPhone.toLowerCase());
        if (merchant == null) {
            merchant = merchantReadMapper.findByPhone(emailOrPhone);
        }
        if (merchant == null) {
            rateLimiter.recordLoginAttempt(emailOrPhone, false);
            throw new UnauthorizedException("Invalid credentials");
        }
        return merchant;
    }

    private void verifyPassword(String password, Merchant merchant, String identifier) {
        if (!passwordEncoder.verify(password, merchant.getPasswordHash())) {
            rateLimiter.recordLoginAttempt(identifier, false);
            throw new UnauthorizedException("Invalid credentials");
        }
    }

    private String authenticateWithKeycloak(String email, String password) {
        try {
            return identityProviderService.authenticateUser(email, password);
        } catch (RuntimeException e) {
            log.error("Failed to authenticate with Keycloak: {}", e.getMessage());
            return null;
        }
    }

    private void updateLastLogin(Merchant merchant, String ipAddress) {
        merchant.setLastLoginAt(LocalDateTime.now());
        merchant.setLastLoginIp(ipAddress);
        merchantRepository.save(merchant);
    }
}
