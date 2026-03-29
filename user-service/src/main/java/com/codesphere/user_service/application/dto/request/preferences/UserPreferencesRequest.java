package com.codesphere.user_service.application.dto.request.preferences;

import com.codesphere.user_service.domain.preferences.entity.UserPreferences;

public record UserPreferencesRequest(
        String language,
        String currency,
        String timezone,
        UserPreferences.Theme theme,
        NotificationPreferences notifications,
        PrivacySettings privacy) {
    public record NotificationPreferences(
            Boolean emailNotifications,
            Boolean smsNotifications,
            Boolean pushNotifications,
            Boolean marketingEmails,
            Boolean marketingSms) {
    }

    public record PrivacySettings(
            Boolean profileVisibility,
            Boolean showEmail,
            Boolean showPhone) {
    }
}
