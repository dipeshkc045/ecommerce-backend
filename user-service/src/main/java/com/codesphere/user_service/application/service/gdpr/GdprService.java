package com.codesphere.user_service.application.service.gdpr;

import java.util.UUID;

public interface GdprService {
    byte[] exportUserData(UUID userId, String userType);
    void deleteUserData(UUID userId, String userType);
    void updateConsent(UUID userId, String userType, boolean consent);
    void updateCookieConsent(UUID userId, String userType, boolean consent);
}

