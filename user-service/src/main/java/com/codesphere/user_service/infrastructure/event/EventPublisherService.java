package com.codesphere.user_service.infrastructure.event;

import java.util.UUID;

public interface EventPublisherService {
    void publishUserRegisteredEvent(UUID userId, String email, String userType);
    void publishUserLoggedInEvent(UUID userId, String email, String userType, String ipAddress);
    void publishMerchantKycVerifiedEvent(UUID merchantId, String email);
}

