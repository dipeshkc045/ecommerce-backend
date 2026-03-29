package com.codesphere.user_service.application.service.auth.impl;

import com.codesphere.user_service.domain.common.AccountStatus;
import com.codesphere.user_service.domain.common.UserType;
import com.codesphere.user_service.application.dto.request.auth.CustomerRegistrationRequest;
import com.codesphere.user_service.application.dto.response.auth.LoginResponse;
import com.codesphere.user_service.application.dto.response.auth.RegistrationResponse;
import com.codesphere.user_service.domain.user.entity.Customer;
import com.codesphere.user_service.shared.exception.BadRequestException;
import com.codesphere.user_service.shared.exception.UnauthorizedException;
import com.codesphere.user_service.domain.user.repository.CustomerRepository;
import com.codesphere.user_service.application.service.auth.AuthenticationService;
import com.codesphere.user_service.application.service.auth.RegistrationService;
import com.codesphere.user_service.domain.user.service.AccountStatusChecker;
import com.codesphere.user_service.infrastructure.security.encoder.PasswordEncoder;
import com.codesphere.user_service.infrastructure.mybatis.mapper.CustomerReadMapper;
import com.codesphere.user_service.infrastructure.keycloak.IdentityProviderService;
import com.codesphere.user_service.infrastructure.event.EventPublisherService;
import com.codesphere.user_service.infrastructure.security.rate.RateLimiter;
import com.codesphere.user_service.application.service.verification.VerificationService;
import org.springframework.beans.factory.annotation.Qualifier;
import com.codesphere.user_service.application.mapper.UserMapper;
import com.codesphere.user_service.domain.user.service.impl.CustomerValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
public class CustomerRegistrationService implements RegistrationService<CustomerRegistrationRequest>, AuthenticationService {
    private final CustomerRepository customerRepository;
    private final CustomerReadMapper customerReadMapper;
    private final PasswordEncoder passwordEncoder;
    private final IdentityProviderService identityProviderService;
    private final EventPublisherService eventPublisherService;
    private final RateLimiter rateLimiter;
    private final CustomerValidator validator;
    private final AccountStatusChecker accountStatusChecker;
    private final UserMapper userMapper;
    private final VerificationService verificationService;

    public CustomerRegistrationService(
            CustomerRepository customerRepository,
            CustomerReadMapper customerReadMapper,
            PasswordEncoder passwordEncoder,
            IdentityProviderService identityProviderService,
            EventPublisherService eventPublisherService,
            RateLimiter rateLimiter,
            CustomerValidator validator,
            @Qualifier("customerAccountStatusChecker") AccountStatusChecker accountStatusChecker,
            UserMapper userMapper,
            VerificationService verificationService) {
        this.customerRepository = customerRepository;
        this.customerReadMapper = customerReadMapper;
        this.passwordEncoder = passwordEncoder;
        this.identityProviderService = identityProviderService;
        this.eventPublisherService = eventPublisherService;
        this.rateLimiter = rateLimiter;
        this.validator = validator;
        this.accountStatusChecker = accountStatusChecker;
        this.userMapper = userMapper;
        this.verificationService = verificationService;
    }

    @Override
    @Transactional
    @SuppressWarnings("null")
    public RegistrationResponse register(CustomerRegistrationRequest request) {
        validateRateLimit(request.email());
        validator.validateRegistration(request);

        // Double-check email uniqueness right before creating (race condition protection)
        String email = request.email().toLowerCase();
        if (customerReadMapper.existsByEmail(email)) {
            throw new com.codesphere.user_service.shared.exception.ConflictException("Email already registered");
        }

        String passwordHash = passwordEncoder.hash(request.password());
        Customer customer = buildCustomer(request, passwordHash);

        try {
            createKeycloakUser(customer, request.password());
        } catch (RuntimeException e) {
            log.error("Failed to create Keycloak user for email {}: {}", email, e.getMessage());
            throw new BadRequestException("Failed to create user account. Please try again later.");
        }

        try {
            customer = customerRepository.save(customer);
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            log.error("Duplicate email detected during save for {}: {}", email, e.getMessage());
            // Note: Keycloak user may have been created, but this is acceptable
            // as the user can be cleaned up manually if needed
            throw new com.codesphere.user_service.shared.exception.ConflictException("Email already registered");
        }

        rateLimiter.recordRegistrationAttempt(request.email());

        eventPublisherService.publishUserRegisteredEvent(
                customer.getId(), customer.getEmail(), UserType.CUSTOMER.name());

        // Send verification emails/OTPs after successful registration
        // Use the overloaded method that accepts Customer object directly to avoid DB fetch issues
        try {
            verificationService.sendEmailVerification(customer);
            // verificationService.sendPhoneVerificationOtp(customer);
        } catch (RuntimeException e) {
            log.error("Failed to send verification emails/OTPs for customer {}: {}", customer.getId(), e.getMessage(), e);
            // Don't fail registration if verification email/OTP sending fails
        }

        return userMapper.toRegistrationResponse(customer);
    }

    @Override
    public LoginResponse authenticate(String emailOrPhone, String password, String ipAddress) {
        validateLoginRateLimit(emailOrPhone);
        Customer customer = findCustomer(emailOrPhone);
        verifyPassword(password, customer, emailOrPhone);
        accountStatusChecker.checkAccountStatus(customer);

        String accessToken = authenticateWithKeycloak(customer.getEmail(), password);
        updateLastLogin(customer, ipAddress);
        rateLimiter.recordLoginAttempt(emailOrPhone, true);

        eventPublisherService.publishUserLoggedInEvent(
                customer.getId(), customer.getEmail(), UserType.CUSTOMER.name(), ipAddress);

        boolean requiresVerification = !customer.getEmailVerified() || !customer.getPhoneVerified();
        return userMapper.toLoginResponse(customer, accessToken, requiresVerification);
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
                    String.format("Too many login attempts. Please try again later. Remaining attempts: %d", remaining)
            );
        }
    }

    private Customer buildCustomer(CustomerRegistrationRequest request, String passwordHash) {
        Customer customer = new Customer();
        customer.setEmail(request.email().toLowerCase());
        customer.setPhone(request.phone());
        customer.setFirstName(request.firstName());
        customer.setLastName(request.lastName());
        customer.setPasswordHash(passwordHash);
        customer.setStatus(AccountStatus.PENDING_VERIFICATION);
        customer.setEmailVerified(false);
        customer.setPhoneVerified(false);
        return customer;
    }

    private void createKeycloakUser(Customer customer, String password) {
        String keycloakId = identityProviderService.createUser(
                customer.getEmail(),
                customer.getFirstName(),
                customer.getLastName(),
                password,
                UserType.CUSTOMER.name()
        );
        customer.setKeycloakId(keycloakId);
    }

    private Customer findCustomer(String emailOrPhone) {
        Customer customer = customerReadMapper.findByEmail(emailOrPhone.toLowerCase());
        if (customer == null) {
            customer = customerReadMapper.findByPhone(emailOrPhone);
        }
        if (customer == null) {
                    rateLimiter.recordLoginAttempt(emailOrPhone, false);
            throw new UnauthorizedException("Invalid credentials");
        }
        return customer;
    }

    private void verifyPassword(String password, Customer customer, String identifier) {
        if (!passwordEncoder.verify(password, customer.getPasswordHash())) {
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

    private void updateLastLogin(Customer customer, String ipAddress) {
        Customer customerData = customerRepository.findByKeycloakId(customer.getKeycloakId())
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        customerData.setLastLoginAt(LocalDateTime.now());
        customerData.setLastLoginIp(ipAddress);
        customerRepository.save(customerData);
    }
}

