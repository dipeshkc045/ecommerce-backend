package com.codesphere.user_service.application.service.oauth.impl;

import com.codesphere.user_service.application.dto.request.oauth.OAuthLoginRequest;
import com.codesphere.user_service.application.dto.response.auth.LoginResponse;
import com.codesphere.user_service.application.mapper.UserMapper;
import com.codesphere.user_service.application.service.oauth.OAuthService;
import com.codesphere.user_service.domain.common.AccountStatus;
import com.codesphere.user_service.domain.common.KycStatus;
import com.codesphere.user_service.domain.common.UserType;
import com.codesphere.user_service.domain.user.entity.Customer;
import com.codesphere.user_service.domain.user.entity.Merchant;
import com.codesphere.user_service.domain.user.repository.CustomerRepository;
import com.codesphere.user_service.domain.user.repository.MerchantRepository;
import com.codesphere.user_service.infrastructure.event.EventPublisherService;
import com.codesphere.user_service.infrastructure.keycloak.IdentityProviderService;
import com.codesphere.user_service.infrastructure.mybatis.mapper.CustomerReadMapper;
import com.codesphere.user_service.infrastructure.mybatis.mapper.MerchantReadMapper;
import com.codesphere.user_service.infrastructure.security.rate.RateLimiter;
import com.codesphere.user_service.shared.exception.BadRequestException;
import com.codesphere.user_service.shared.exception.ResourceNotFoundException;
import com.codesphere.user_service.shared.exception.UnauthorizedException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OAuthServiceImpl implements OAuthService {
    private static final ParameterizedTypeReference<Map<String, Object>> MAP_RESPONSE_TYPE =
            new ParameterizedTypeReference<>() {};
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final CustomerRepository customerRepository;
    private final MerchantRepository merchantRepository;
    private final CustomerReadMapper customerReadMapper;
    private final MerchantReadMapper merchantReadMapper;
    private final IdentityProviderService identityProviderService;
    private final EventPublisherService eventPublisherService;
    private final RateLimiter rateLimiter;
    private final UserMapper userMapper;
    private final RestTemplate restTemplate;

    @Override
    @Transactional
    public LoginResponse loginWithGoogle(OAuthLoginRequest request, String ipAddress) {
        validateRateLimit("oauth_user"); // We don't have the email yet

        try {
            // Verify the OAuth token with Google
            String userEmail = verifyGoogleToken(request.getToken());

            // Check if user exists, create if not
            Object user = findOrCreateUser(userEmail, "OAuth", "User", UserType.CUSTOMER);

            // Update last login
            updateLastLogin(user, UserType.CUSTOMER, ipAddress);
            rateLimiter.recordLoginAttempt(userEmail, true);

            // Publish event
            eventPublisherService.publishUserLoggedInEvent(
                    getUserId(user, UserType.CUSTOMER),
                    userEmail,
                    UserType.CUSTOMER.name(),
                    ipAddress);

            return createLoginResponse(user, UserType.CUSTOMER);
        } catch (RuntimeException e) {
            log.error("Google OAuth login failed: {}", e.getMessage(), e);
            rateLimiter.recordLoginAttempt("oauth_user", false);
            throw new UnauthorizedException("Google OAuth login failed");
        }
    }

    @Override
    @Transactional
    public LoginResponse loginWithFacebook(OAuthLoginRequest request, String ipAddress) {
        validateRateLimit("oauth_user"); // We don't have the email yet

        try {
            // Verify the OAuth token with Facebook
            String userEmail = verifyFacebookToken(request.getToken());

            // Check if user exists, create if not
            Object user = findOrCreateUser(userEmail, "OAuth", "User", UserType.CUSTOMER);

            // Update last login
            updateLastLogin(user, UserType.CUSTOMER, ipAddress);
            rateLimiter.recordLoginAttempt(userEmail, true);

            // Publish event
            eventPublisherService.publishUserLoggedInEvent(
                    getUserId(user, UserType.CUSTOMER),
                    userEmail,
                    UserType.CUSTOMER.name(),
                    ipAddress);

            return createLoginResponse(user, UserType.CUSTOMER);
        } catch (RuntimeException e) {
            log.error("Facebook OAuth login failed: {}", e.getMessage(), e);
            rateLimiter.recordLoginAttempt("oauth_user", false);
            throw new UnauthorizedException("Facebook OAuth login failed");
        }
    }

    @Override
    @Transactional
    public LoginResponse loginWithApple(OAuthLoginRequest request, String ipAddress) {
        validateRateLimit("oauth_user"); // We don't have the email yet

        try {
            // Verify the OAuth token with Apple
            String userEmail = verifyAppleToken(request.getToken());

            // Check if user exists, create if not
            Object user = findOrCreateUser(userEmail, "OAuth", "User", UserType.CUSTOMER);

            // Update last login
            updateLastLogin(user, UserType.CUSTOMER, ipAddress);
            rateLimiter.recordLoginAttempt(userEmail, true);

            // Publish event
            eventPublisherService.publishUserLoggedInEvent(
                    getUserId(user, UserType.CUSTOMER),
                    userEmail,
                    UserType.CUSTOMER.name(),
                    ipAddress);

            return createLoginResponse(user, UserType.CUSTOMER);
        } catch (RuntimeException e) {
            log.error("Apple OAuth login failed: {}", e.getMessage(), e);
            rateLimiter.recordLoginAttempt("oauth_user", false);
            throw new UnauthorizedException("Apple OAuth login failed");
        }
    }

    @Override
    @Transactional
    public void linkOAuthAccount(UUID userId, String userType, String provider, String providerId) {
        if (UserType.CUSTOMER.name().equals(userType)) {
            Customer customer = getCustomer(userId);

            switch (provider.toUpperCase()) {
                case "GOOGLE":
                    customer.setGoogleId(providerId);
                    break;
                case "FACEBOOK":
                    customer.setFacebookId(providerId);
                    break;
                case "APPLE":
                    customer.setAppleId(providerId);
                    break;
                default:
                    throw new BadRequestException("Unsupported OAuth provider: " + provider);
            }

            customerRepository.save(customer);
        } else if (UserType.MERCHANT.name().equals(userType)) {
            getMerchant(userId);

            // Merchants don't have OAuth fields in the current schema
            throw new UnsupportedOperationException("OAuth linking not supported for merchants");
        }
    }

    @Override
    @Transactional
    public void unlinkOAuthAccount(UUID userId, String userType, String provider) {
        if (UserType.CUSTOMER.name().equals(userType)) {
            Customer customer = getCustomer(userId);

            switch (provider.toUpperCase()) {
                case "GOOGLE":
                    customer.setGoogleId(null);
                    break;
                case "FACEBOOK":
                    customer.setFacebookId(null);
                    break;
                case "APPLE":
                    customer.setAppleId(null);
                    break;
                default:
                    throw new BadRequestException("Unsupported OAuth provider: " + provider);
            }

            customerRepository.save(customer);
        } else if (UserType.MERCHANT.name().equals(userType)) {
            getMerchant(userId);

            // Merchants don't have OAuth fields in the current schema
            throw new UnsupportedOperationException("OAuth unlinking not supported for merchants");
        }
    }

    private String verifyGoogleToken(String token) {
        try {
            String url = "https://oauth2.googleapis.com/tokeninfo?id_token=" + token;
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    url,
                    Objects.requireNonNull(HttpMethod.GET),
                    HttpEntity.EMPTY,
                    Objects.requireNonNull(MAP_RESPONSE_TYPE));

            Map<String, Object> userInfo = response.getBody();
            if (response.getStatusCode().is2xxSuccessful() && userInfo != null) {
                String email = (String) userInfo.get("email");
                Boolean emailVerified = (Boolean) userInfo.get("email_verified");

                if (email != null && emailVerified != null && emailVerified) {
                    return email;
                }
            }
            throw new UnauthorizedException("Invalid Google token");
        } catch (RuntimeException e) {
            log.error("Error verifying Google token: {}", e.getMessage(), e);
            throw new UnauthorizedException("Failed to verify Google token");
        }
    }

    private String verifyFacebookToken(String token) {
        try {
            // For Facebook, we need to make a request to their API to verify the token
            String url = "https://graph.facebook.com/me?access_token=" + token + "&fields=email";
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    url,
                    Objects.requireNonNull(HttpMethod.GET),
                    HttpEntity.EMPTY,
                    Objects.requireNonNull(MAP_RESPONSE_TYPE));

            Map<String, Object> userInfo = response.getBody();
            if (response.getStatusCode().is2xxSuccessful() && userInfo != null) {
                String email = (String) userInfo.get("email");

                if (email != null) {
                    return email;
                }
            }
            throw new UnauthorizedException("Invalid Facebook token");
        } catch (RuntimeException e) {
            log.error("Error verifying Facebook token: {}", e.getMessage(), e);
            throw new UnauthorizedException("Failed to verify Facebook token");
        }
    }

    private String verifyAppleToken(String token) {
        try {
            // For Apple, token verification is more complex and typically requires server-side verification
            // This is a simplified version - in production, you'd want to verify the JWT signature
            // For now, we'll just parse the token to extract the email (assuming it's a JWT)
            String[] chunks = token.split("\\.");
            if (chunks.length >= 2) {
                // Decode the payload (second chunk)
                String payload = new String(java.util.Base64.getUrlDecoder().decode(chunks[1]));
                Map<String, Object> claims = OBJECT_MAPPER.readValue(payload, new TypeReference<>() {});

                String email = (String) claims.get("email");
                if (email != null) {
                    return email;
                }
            }
            throw new UnauthorizedException("Invalid Apple token");
        } catch (JsonProcessingException e) {
            log.error("Error parsing Apple token: {}", e.getMessage(), e);
            throw new UnauthorizedException("Failed to verify Apple token");
        } catch (RuntimeException e) {
            log.error("Error verifying Apple token: {}", e.getMessage(), e);
            throw new UnauthorizedException("Failed to verify Apple token");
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

    private void validateRateLimit(String identifier) {
        if (!rateLimiter.isLoginAllowed(identifier)) {
            long remaining = rateLimiter.getRemainingLoginAttempts(identifier);
            throw new BadRequestException(
                    String.format("Too many login attempts. Please try again later. Remaining attempts: %d", remaining)
            );
        }
    }

    private Object findOrCreateUser(String email, String firstName, String lastName, UserType userType) {
        if (userType == UserType.CUSTOMER) {
            String normalizedEmail = email.toLowerCase();
            Customer existing = customerReadMapper.findByEmail(normalizedEmail);
            if (existing != null) {
                return existing;
            }

            Customer newCustomer = new Customer();
            newCustomer.setEmail(normalizedEmail);
            newCustomer.setFirstName(firstName);
            newCustomer.setLastName(lastName);
            newCustomer.setStatus(AccountStatus.PENDING_VERIFICATION);
            newCustomer.setEmailVerified(true); // OAuth users are considered verified
            newCustomer.setPhoneVerified(false);

            try {
                String keycloakId = identityProviderService.createUser(
                        newCustomer.getEmail(),
                        newCustomer.getFirstName(),
                        newCustomer.getLastName(),
                        UUID.randomUUID().toString(), // Generate a random password for OAuth users
                        UserType.CUSTOMER.name()
                );
                newCustomer.setKeycloakId(keycloakId);
            } catch (RuntimeException e) {
                log.error("Failed to create user in Keycloak: {}", e.getMessage());
            }

            return customerRepository.save(newCustomer);
        } else {
            String normalizedEmail = email.toLowerCase();
            Merchant existing = merchantReadMapper.findByEmail(normalizedEmail);
            if (existing != null) {
                return existing;
            }

            Merchant newMerchant = new Merchant();
            newMerchant.setEmail(normalizedEmail);
            newMerchant.setFirstName(firstName);
            newMerchant.setLastName(lastName);
            newMerchant.setStatus(AccountStatus.PENDING_VERIFICATION);
            newMerchant.setEmailVerified(true); // OAuth users are considered verified
            newMerchant.setPhoneVerified(false);
            newMerchant.setKycStatus(KycStatus.PENDING);

            try {
                String keycloakId = identityProviderService.createUser(
                        newMerchant.getEmail(),
                        newMerchant.getFirstName(),
                        newMerchant.getLastName(),
                        UUID.randomUUID().toString(), // Generate a random password for OAuth users
                        UserType.MERCHANT.name()
                );
                newMerchant.setKeycloakId(keycloakId);
            } catch (RuntimeException e) {
                log.error("Failed to create user in Keycloak: {}", e.getMessage());
            }

            return merchantRepository.save(newMerchant);
        }
    }

    private void updateLastLogin(Object user, UserType userType, String ipAddress) {
        if (userType == UserType.CUSTOMER) {
            Customer customer = (Customer) user;
            customer.setLastLoginAt(LocalDateTime.now());
            customer.setLastLoginIp(ipAddress);
            customerRepository.save(customer);
        } else {
            Merchant merchant = (Merchant) user;
            merchant.setLastLoginAt(LocalDateTime.now());
            merchant.setLastLoginIp(ipAddress);
            merchantRepository.save(merchant);
        }
    }

    private UUID getUserId(Object user, UserType userType) {
        if (userType == UserType.CUSTOMER) {
            return ((Customer) user).getId();
        } else {
            return ((Merchant) user).getId();
        }
    }

    private LoginResponse createLoginResponse(Object user, UserType userType) {
        if (userType == UserType.CUSTOMER) {
            Customer customer = (Customer) user;
            boolean requiresVerification = !customer.getEmailVerified() || !customer.getPhoneVerified();
            return userMapper.toLoginResponse(customer, null, requiresVerification);
        } else {
            Merchant merchant = (Merchant) user;
            boolean requiresVerification = !merchant.getEmailVerified() || !merchant.getPhoneVerified();
            boolean requiresKyc = merchant.getKycStatus() != KycStatus.VERIFIED;
            return userMapper.toLoginResponse(merchant, null, requiresVerification, requiresKyc);
        }
    }
}