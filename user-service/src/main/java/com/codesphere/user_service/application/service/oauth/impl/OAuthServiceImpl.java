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
import com.codesphere.user_service.infrastructure.security.oauth.GoogleTokenVerifier;
import com.codesphere.user_service.infrastructure.security.oauth.OAuthCredentialGenerator;
import com.codesphere.user_service.infrastructure.security.rate.RateLimiter;
import com.codesphere.user_service.infrastructure.security.encoder.PasswordEncoder;
import com.codesphere.user_service.shared.exception.BadRequestException;
import com.codesphere.user_service.shared.exception.ResourceNotFoundException;
import com.codesphere.user_service.shared.exception.UnauthorizedException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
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
    private final PasswordEncoder passwordEncoder;
    
    private final GoogleTokenVerifier googleTokenVerifier;
    private final OAuthCredentialGenerator oAuthCredentialGenerator;

    @Override
    @Transactional
    public LoginResponse loginWithGoogle(OAuthLoginRequest request, String ipAddress) {
        validateRateLimit("oauth_google_" + ipAddress);

        try {
            GoogleIdToken.Payload payload = verifyGooglePayload(request.getToken());
            String email = payload.getEmail();
            String firstName = (String) payload.get("given_name");
            String lastName = (String) payload.get("family_name");
            String googleId = payload.getSubject();

            Customer customer = findCustomerForGoogleLogin(email, firstName, lastName, googleId);
            return completeCustomerOAuthAuthentication(customer, ipAddress);
        } catch (BadRequestException | UnauthorizedException e) {
            rateLimiter.recordLoginAttempt("oauth_google_" + ipAddress, false);
            throw e;
        } catch (Exception e) {
            log.error("Google OAuth login failed: {}", e.getMessage());
            rateLimiter.recordLoginAttempt("oauth_google_" + ipAddress, false);
            throw new UnauthorizedException("Google authentication failed: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public LoginResponse signupWithGoogle(OAuthLoginRequest request, String ipAddress) {
        return loginWithGoogle(request, ipAddress);
    }

    @Override
    @Transactional
    public LoginResponse loginWithFacebook(OAuthLoginRequest request, String ipAddress) {
        // Implementation for Facebook (keeping existing logic but fixing response)
        validateRateLimit("oauth_facebook_" + ipAddress);
        try {
            String userEmail = verifyFacebookToken(request.getToken());
            Object user = findOrCreateUser(userEmail, "OAuth", "User", UserType.CUSTOMER, null, "FACEBOOK");
            
            // For now, we use deterministic password even for Facebook
            String password = oAuthCredentialGenerator.generateDeterministicPassword(userEmail);
            String accessToken = identityProviderService.authenticateUser(userEmail, password);

            updateLastLogin(user, UserType.CUSTOMER, ipAddress);
            return createLoginResponse(user, UserType.CUSTOMER, accessToken);
        } catch (Exception e) {
            throw new UnauthorizedException("Facebook OAuth login failed");
        }
    }

    @Override
    @Transactional
    public LoginResponse loginWithApple(OAuthLoginRequest request, String ipAddress) {
        // Implementation for Apple (keeping existing logic but fixing response)
        validateRateLimit("oauth_apple_" + ipAddress);
        try {
            String userEmail = verifyAppleToken(request.getToken());
            Object user = findOrCreateUser(userEmail, "OAuth", "User", UserType.CUSTOMER, null, "APPLE");
            
            String password = oAuthCredentialGenerator.generateDeterministicPassword(userEmail);
            String accessToken = identityProviderService.authenticateUser(userEmail, password);

            updateLastLogin(user, UserType.CUSTOMER, ipAddress);
            return createLoginResponse(user, UserType.CUSTOMER, accessToken);
        } catch (Exception e) {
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
            throw new UnsupportedOperationException("OAuth unlinking not supported for merchants");
        }
    }

    private String verifyFacebookToken(String token) {
        try {
            String url = "https://graph.facebook.com/me?access_token=" + token + "&fields=email";
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    url,
                    Objects.requireNonNull(HttpMethod.GET),
                    HttpEntity.EMPTY,
                    Objects.requireNonNull(MAP_RESPONSE_TYPE));

            Map<String, Object> userInfo = response.getBody();
            if (response.getStatusCode().is2xxSuccessful() && userInfo != null) {
                String email = (String) userInfo.get("email");
                if (email != null) return email;
            }
            throw new UnauthorizedException("Invalid Facebook token");
        } catch (RuntimeException e) {
            throw new UnauthorizedException("Failed to verify Facebook token");
        }
    }

    private String verifyAppleToken(String token) {
        try {
            String[] chunks = token.split("\\.");
            if (chunks.length >= 2) {
                String payload = new String(java.util.Base64.getUrlDecoder().decode(chunks[1]));
                Map<String, Object> claims = OBJECT_MAPPER.readValue(payload, new TypeReference<>() {});
                String email = (String) claims.get("email");
                if (email != null) return email;
            }
            throw new UnauthorizedException("Invalid Apple token");
        } catch (JsonProcessingException e) {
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
            throw new BadRequestException("Too many attempts. Please try again later.");
        }
    }

    private GoogleIdToken.Payload verifyGooglePayload(String token) {
        GoogleIdToken.Payload payload = googleTokenVerifier.verify(token);
        if (payload == null) {
            throw new UnauthorizedException("Invalid Google token");
        }
        return payload;
    }

    private Customer findCustomerForGoogleLogin(String email, String firstName, String lastName, String googleId) {
        String normalizedEmail = email.toLowerCase();
        Customer existing = customerRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElse(null);

        if (existing != null) {
            boolean updated = false;
            if (existing.getGoogleId() == null || existing.getGoogleId().isBlank()) {
                existing.setGoogleId(googleId);
                updated = true;
            } else if (!googleId.equals(existing.getGoogleId())) {
                throw new UnauthorizedException(
                        "This Google account is linked differently. Please use your original sign-in method.");
            }

            String deterministicPassword = oAuthCredentialGenerator.generateDeterministicPassword(normalizedEmail);
            ensureCustomerExistsInIdentityProvider(existing, deterministicPassword);

            if (updated) {
                return customerRepository.save(existing);
            }
            return existing;
        }

        String safeFirstName = firstName == null || firstName.isBlank() ? "Google" : firstName;
        String safeLastName = lastName == null || lastName.isBlank() ? "User" : lastName;
        String deterministicPassword = oAuthCredentialGenerator.generateDeterministicPassword(normalizedEmail);

        Customer newCustomer = new Customer();
        newCustomer.setEmail(normalizedEmail);
        newCustomer.setPhone(generateOAuthPlaceholderPhone(normalizedEmail));
        newCustomer.setFirstName(safeFirstName);
        newCustomer.setLastName(safeLastName);
        newCustomer.setPasswordHash(passwordEncoder.hash(deterministicPassword));
        newCustomer.setStatus(AccountStatus.ACTIVE);
        newCustomer.setEmailVerified(true);
        newCustomer.setPhoneVerified(false);
        newCustomer.setGoogleId(googleId);

        try {
            String keycloakId = identityProviderService.createUser(
                    newCustomer.getEmail(),
                    newCustomer.getFirstName(),
                    newCustomer.getLastName(),
                    deterministicPassword,
                    UserType.CUSTOMER.name()
            );
            newCustomer.setKeycloakId(keycloakId);
        } catch (RuntimeException e) {
            log.error("Failed to create Google signup user in Keycloak: {}", e.getMessage());
        }

        return customerRepository.save(newCustomer);
    }

    private LoginResponse completeCustomerOAuthAuthentication(Customer customer, String ipAddress) {
        String password = oAuthCredentialGenerator.generateDeterministicPassword(customer.getEmail());
        String accessToken = identityProviderService.authenticateUser(customer.getEmail(), password);

        updateLastLogin(customer, UserType.CUSTOMER, ipAddress);
        rateLimiter.recordLoginAttempt(customer.getEmail(), true);

        eventPublisherService.publishUserLoggedInEvent(
                customer.getId(),
                customer.getEmail(),
                UserType.CUSTOMER.name(),
                ipAddress);

        return createLoginResponse(customer, UserType.CUSTOMER, accessToken);
    }

    private Object findOrCreateUser(String email, String firstName, String lastName, UserType userType, String providerId, String provider) {
        String normalizedEmail = email.toLowerCase();
        String deterministicPassword = oAuthCredentialGenerator.generateDeterministicPassword(normalizedEmail);

        if (userType == UserType.CUSTOMER) {
            Customer existing = customerReadMapper.findByEmail(normalizedEmail);
            if (existing != null) {
                // Link if not linked
                boolean updated = false;
                if ("GOOGLE".equals(provider) && existing.getGoogleId() == null) {
                    existing.setGoogleId(providerId);
                    updated = true;
                }
                ensureCustomerExistsInIdentityProvider(existing, deterministicPassword);

                if (updated) {
                    customerRepository.save(existing);
                }

                return existing;
            }

            Customer newCustomer = new Customer();
            newCustomer.setEmail(normalizedEmail);
            newCustomer.setPhone(generateOAuthPlaceholderPhone(normalizedEmail));
            newCustomer.setFirstName(firstName);
            newCustomer.setLastName(lastName);
            newCustomer.setPasswordHash(passwordEncoder.hash(deterministicPassword));
            newCustomer.setStatus(AccountStatus.ACTIVE);
            newCustomer.setEmailVerified(true);
            newCustomer.setPhoneVerified(false);
            if ("GOOGLE".equals(provider)) newCustomer.setGoogleId(providerId);

            try {
                String keycloakId = identityProviderService.createUser(
                        newCustomer.getEmail(),
                        newCustomer.getFirstName(),
                        newCustomer.getLastName(),
                        deterministicPassword,
                        UserType.CUSTOMER.name()
                );
                newCustomer.setKeycloakId(keycloakId);
            } catch (RuntimeException e) {
                log.error("Failed to create user in Keycloak: {}", e.getMessage());
            }

            return customerRepository.save(newCustomer);
        } else {
            // Similar logic for Merchant if needed
            Merchant existing = merchantReadMapper.findByEmail(normalizedEmail);
            if (existing != null) return existing;

            Merchant newMerchant = new Merchant();
            newMerchant.setEmail(normalizedEmail);
            newMerchant.setFirstName(firstName);
            newMerchant.setLastName(lastName);
            newMerchant.setStatus(AccountStatus.ACTIVE);
            newMerchant.setEmailVerified(true);
            newMerchant.setKycStatus(KycStatus.PENDING);

            try {
                String keycloakId = identityProviderService.createUser(
                        newMerchant.getEmail(),
                        newMerchant.getFirstName(),
                        newMerchant.getLastName(),
                        deterministicPassword,
                        UserType.MERCHANT.name()
                );
                newMerchant.setKeycloakId(keycloakId);
            } catch (RuntimeException e) {
                log.error("Failed to create user in Keycloak: {}", e.getMessage());
            }

            return merchantRepository.save(newMerchant);
        }
    }

    private void ensureCustomerExistsInIdentityProvider(Customer customer, String deterministicPassword) {
        try {
            if (customer.getKeycloakId() != null && !customer.getKeycloakId().isBlank()) {
                return;
            }

            if (identityProviderService.userExists(customer.getEmail())) {
                log.info("Keycloak user already exists for customer {}", customer.getEmail());
                return;
            }

            String keycloakId = identityProviderService.createUser(
                    customer.getEmail(),
                    customer.getFirstName(),
                    customer.getLastName(),
                    deterministicPassword,
                    UserType.CUSTOMER.name()
            );
            customer.setKeycloakId(keycloakId);
            customerRepository.save(customer);
            log.info("Recovered missing Keycloak account for customer {}", customer.getEmail());
        } catch (RuntimeException e) {
            log.error("Failed to ensure Keycloak account for existing customer {}: {}", customer.getEmail(), e.getMessage(), e);
        }
    }

    private String generateOAuthPlaceholderPhone(String email) {
        int hash = Math.abs(email.hashCode());
        return String.format("+999%010d", hash);
    }

    private void updateLastLogin(Object user, UserType userType, String ipAddress) {
        if (userType == UserType.CUSTOMER) {
            Customer customer = (Customer) user;
            Customer managedCustomer = customerRepository.findById(customer.getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            UserType.CUSTOMER.name(), customer.getId().toString()));
            managedCustomer.setLastLoginAt(LocalDateTime.now());
            managedCustomer.setLastLoginIp(ipAddress);
            customerRepository.save(managedCustomer);
        } else {
            Merchant merchant = (Merchant) user;
            Merchant managedMerchant = merchantRepository.findById(merchant.getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            UserType.MERCHANT.name(), merchant.getId().toString()));
            managedMerchant.setLastLoginAt(LocalDateTime.now());
            managedMerchant.setLastLoginIp(ipAddress);
            merchantRepository.save(managedMerchant);
        }
    }

    private UUID getUserId(Object user, UserType userType) {
        return (userType == UserType.CUSTOMER) ? ((Customer) user).getId() : ((Merchant) user).getId();
    }

    private LoginResponse createLoginResponse(Object user, UserType userType, String accessToken) {
        if (userType == UserType.CUSTOMER) {
            Customer customer = (Customer) user;
            boolean requiresVerification = !customer.getEmailVerified() || !customer.getPhoneVerified();
            return userMapper.toLoginResponse(customer, accessToken, requiresVerification);
        } else {
            Merchant merchant = (Merchant) user;
            boolean requiresVerification = !merchant.getEmailVerified() || !merchant.getPhoneVerified();
            boolean requiresKyc = merchant.getKycStatus() != KycStatus.VERIFIED;
            return userMapper.toLoginResponse(merchant, accessToken, requiresVerification, requiresKyc);
        }
    }
}
