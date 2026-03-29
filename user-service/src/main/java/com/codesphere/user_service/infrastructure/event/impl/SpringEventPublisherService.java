package com.codesphere.user_service.infrastructure.event.impl;

import com.codesphere.user_service.infrastructure.event.EventPublisherService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
public class SpringEventPublisherService implements EventPublisherService {
    private final ApplicationEventPublisher eventPublisher;

    public SpringEventPublisherService(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @Override
    public void publishUserRegisteredEvent(UUID userId, String email, String userType) {
        UserRegisteredEvent event = new UserRegisteredEvent(userId, email, userType);
        eventPublisher.publishEvent(event);
        log.info("Published UserRegisteredEvent for user: {} ({})", email, userType);
    }

    @Override
    public void publishUserLoggedInEvent(UUID userId, String email, String userType, String ipAddress) {
        UserLoggedInEvent event = new UserLoggedInEvent(userId, email, userType, ipAddress);
        eventPublisher.publishEvent(event);
        log.info("Published UserLoggedInEvent for user: {} ({})", email, userType);
    }

    @Override
    public void publishMerchantKycVerifiedEvent(UUID merchantId, String email) {
        MerchantKycVerifiedEvent event = new MerchantKycVerifiedEvent(merchantId, email);
        eventPublisher.publishEvent(event);
        log.info("Published MerchantKycVerifiedEvent for merchant: {}", email);
    }

    // Event classes
    public static class UserRegisteredEvent {
        private final UUID userId;
        private final String email;
        private final String userType;

        public UserRegisteredEvent(UUID userId, String email, String userType) {
            this.userId = userId;
            this.email = email;
            this.userType = userType;
        }

        public UUID getUserId() { return userId; }
        public String getEmail() { return email; }
        public String getUserType() { return userType; }
    }

    public static class UserLoggedInEvent {
        private final UUID userId;
        private final String email;
        private final String userType;
        private final String ipAddress;

        public UserLoggedInEvent(UUID userId, String email, String userType, String ipAddress) {
            this.userId = userId;
            this.email = email;
            this.userType = userType;
            this.ipAddress = ipAddress;
        }

        public UUID getUserId() { return userId; }
        public String getEmail() { return email; }
        public String getUserType() { return userType; }
        public String getIpAddress() { return ipAddress; }
    }

    public static class MerchantKycVerifiedEvent {
        private final UUID merchantId;
        private final String email;

        public MerchantKycVerifiedEvent(UUID merchantId, String email) {
            this.merchantId = merchantId;
            this.email = email;
        }

        public UUID getMerchantId() { return merchantId; }
        public String getEmail() { return email; }
    }
}

