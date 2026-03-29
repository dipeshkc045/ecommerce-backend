package com.codesphere.user_service.application.service.security.impl;

import com.codesphere.user_service.application.dto.response.auth.PreLoginResponse;
import com.codesphere.user_service.application.dto.response.security.LoginHistoryResponse;
import com.codesphere.user_service.application.dto.response.security.SecuritySessionResponse;
import com.codesphere.user_service.application.service.security.SecurityService;
import com.codesphere.user_service.domain.security.entity.LoginHistory;
import com.codesphere.user_service.domain.security.entity.SecuritySession;
import com.codesphere.user_service.domain.user.entity.Customer;
import com.codesphere.user_service.domain.user.entity.Merchant;
import com.codesphere.user_service.domain.security.repository.SecuritySessionRepository;
import com.codesphere.user_service.infrastructure.keycloak.IdentityProviderService;
import com.codesphere.user_service.infrastructure.mybatis.mapper.CustomerReadMapper;
import com.codesphere.user_service.infrastructure.mybatis.mapper.LoginHistoryReadMapper;
import com.codesphere.user_service.infrastructure.mybatis.mapper.MerchantReadMapper;
import com.codesphere.user_service.infrastructure.mybatis.mapper.SecuritySessionReadMapper;
import com.codesphere.user_service.infrastructure.security.encoder.PasswordEncoder;
import com.codesphere.user_service.shared.exception.KeycloakClientException;
import com.codesphere.user_service.shared.exception.UnauthorizedException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class SecurityServiceImpl implements SecurityService {

    private static final String PRE_LOGIN_SCOPE = "pre-login";
    private static final long DEFAULT_EXPIRY = 3600L;

    private final SecuritySessionRepository securitySessionRepository;
    private final CustomerReadMapper customerReadMapper;
    private final MerchantReadMapper merchantReadMapper;
    private final LoginHistoryReadMapper loginHistoryReadMapper;
    private final SecuritySessionReadMapper securitySessionReadMapper;
    private final IdentityProviderService identityProviderService;
    private final PasswordEncoder passwordEncoder;

    // ----------------------------
    // Public Methods
    // ----------------------------

    @Override
    @SuppressWarnings("null")
    public Page<LoginHistoryResponse> getLoginHistory(UUID userId, String userType, Pageable pageable) {
        Objects.requireNonNull(userId, "userId must not be null");
        Objects.requireNonNull(userType, "userType must not be null");
        Objects.requireNonNull(pageable, "pageable must not be null");

        LoginHistory.UserType type = LoginHistory.UserType.valueOf(userType);
        long total = loginHistoryReadMapper.countByUserAndType(userId, type);
        List<LoginHistory> histories = Objects.requireNonNullElseGet(loginHistoryReadMapper.findByUserAndType(
            userId,
            type,
            pageable.getPageSize(),
            pageable.getOffset()), List::of);
        return new PageImpl<>(histories, pageable, total).map(this::mapToLoginHistoryResponse);
    }

    @Override
    public List<SecuritySessionResponse> getActiveSessions(UUID userId, String userType) {
        Objects.requireNonNull(userId, "userId must not be null");
        Objects.requireNonNull(userType, "userType must not be null");

        List<SecuritySession> sessions = securitySessionReadMapper
                .findActiveByUser(userId, SecuritySession.UserType.valueOf(userType));
        if (sessions == null) {
            sessions = List.of();
        }

        return sessions.stream()
                .map(this::mapToSessionResponse)
                .toList();
    }

    @Override
    @Transactional
    public void revokeSession(UUID userId, String userType, UUID sessionId) {
        Objects.requireNonNull(userId, "userId must not be null");
        Objects.requireNonNull(userType, "userType must not be null");
        Objects.requireNonNull(sessionId, "sessionId must not be null");

        SecuritySession session = securitySessionRepository.findById(sessionId)
                .orElseThrow(() -> new UnauthorizedException("Session not found"));

        validateSessionOwnership(userId, userType, session);

        session.setIsActive(false);
        securitySessionRepository.save(session);
        log.info("Session {} revoked for user {}", sessionId, userId);
    }

    @Override
    @Transactional
    public void revokeAllSessions(UUID userId, String userType) {
        Objects.requireNonNull(userId, "userId must not be null");
        Objects.requireNonNull(userType, "userType must not be null");

        List<SecuritySession> sessions = securitySessionRepository
                .findByUserIdAndUserTypeAndIsActiveTrue(userId, SecuritySession.UserType.valueOf(userType));

        sessions.forEach(session -> session.setIsActive(false));
        securitySessionRepository.saveAll(sessions);

        log.info("All sessions revoked for user {}", userId);
    }

    @Override
    public PreLoginResponse initiatePreLogin(String username, String password) {
        Objects.requireNonNull(username, "username must not be null");
        Objects.requireNonNull(password, "password must not be null");
        log.debug("Initiating pre-login for user {}", username);

        UserLookupResult user = findUser(username);
        validatePassword(password, user.passwordHash(), username);

        String accessToken = authenticateWithIdentityProvider(user.email(), password);

        return buildPreLoginResponse(accessToken);
    }

    @Override
    public String completeLoginWithPreToken(String preLoginToken, String username, String password, String ipAddress) {
        log.debug("Completing login for user {}", username);

        if (preLoginToken == null || preLoginToken.isBlank()) {
            throw new UnauthorizedException("Pre-login token is required");
        }

        UserLookupResult user = findUser(username);
        validatePassword(password, user.passwordHash(), username);

        String accessToken = authenticateWithIdentityProvider(user.email(), password);
        log.info("Login successful for user {} from {}", username, ipAddress);
        return accessToken;
    }

    // ----------------------------
    // Private Helpers
    // ----------------------------

    private record UserLookupResult(String email, String passwordHash) {
    }

    private UserLookupResult findUser(String username) {
        Optional<Customer> customer = findCustomer(username);
        if (customer.isPresent()) {
            return new UserLookupResult(customer.get().getEmail(), customer.get().getPasswordHash());
        }

        Optional<Merchant> merchant = findMerchant(username);
        if (merchant.isPresent()) {
            return new UserLookupResult(merchant.get().getEmail(), merchant.get().getPasswordHash());
        }

        log.warn("User not found during pre-login: {}", username);
        throw new UnauthorizedException("User not found");
    }

    private Optional<Customer> findCustomer(String username) {
        Customer customer = customerReadMapper.findByEmail(username.toLowerCase());
        if (customer == null) {
            customer = customerReadMapper.findByPhone(username);
        }
        return Optional.ofNullable(customer);
    }

    private Optional<Merchant> findMerchant(String username) {
        Merchant merchant = merchantReadMapper.findByEmail(username.toLowerCase());
        if (merchant == null) {
            merchant = merchantReadMapper.findByPhone(username);
        }
        return Optional.ofNullable(merchant);
    }

    private void validatePassword(String rawPassword, String storedHash, String username) {
        if (!passwordEncoder.verify(rawPassword, storedHash)) {
            log.warn("Invalid credentials for user {}", username);
            throw new UnauthorizedException("Invalid credentials");
        }
    }

    private String authenticateWithIdentityProvider(String email, String password) {
        try {
            String token = identityProviderService.authenticateUser(email, password);
            if (token == null) {
                throw new UnauthorizedException("Identity provider authentication failed");
            }
            return token;
        } catch (KeycloakClientException ex) {
            log.warn("Identity provider authentication failed for {}: {}", email, ex.getMessage());
            throw new UnauthorizedException("Unable to authenticate user");
        } catch (RuntimeException ex) {
            log.error("Identity provider authentication error: {}", ex.getMessage(), ex);
            throw new UnauthorizedException("Unable to authenticate user");
        }
    }

    private PreLoginResponse buildPreLoginResponse(String accessToken) {
        return new PreLoginResponse(
                accessToken,
                "Bearer",
                DEFAULT_EXPIRY,
                PRE_LOGIN_SCOPE);
    }

    private void validateSessionOwnership(UUID userId, String userType, SecuritySession session) {
        if (!session.getUserId().equals(userId)
                || !session.getUserType().name().equalsIgnoreCase(userType)) {
            throw new UnauthorizedException("Unauthorized session access attempt");
        }
    }

    private LoginHistoryResponse mapToLoginHistoryResponse(LoginHistory history) {
        return LoginHistoryResponse.builder()
                .id(history.getId())
                .loginTimestamp(history.getLoginTimestamp())
                .ipAddress(history.getIpAddress())
                .deviceName(history.getDeviceName())
                .deviceType(history.getDeviceType())
                .browser(history.getBrowser())
                .operatingSystem(history.getOperatingSystem())
                .status(history.getStatus())
                .failureReason(history.getFailureReason())
                .build();
    }

    private SecuritySessionResponse mapToSessionResponse(SecuritySession session) {
        return SecuritySessionResponse.builder()
                .id(session.getId())
                .deviceName(session.getDeviceName())
                .deviceType(session.getDeviceType())
                .browser(session.getBrowser())
                .operatingSystem(session.getOperatingSystem())
                .ipAddress(session.getIpAddress())
                .isActive(session.getIsActive())
                .lastActivityAt(session.getLastActivityAt())
                .createdAt(session.getCreatedAt())
                .build();
    }
}
