package com.codesphere.user_service.application.service.preferences;

import com.codesphere.user_service.application.dto.request.preferences.UserPreferencesRequest;
import com.codesphere.user_service.application.dto.response.preferences.UserPreferencesResponse;
import java.util.UUID;

public interface UserPreferencesService {
    UserPreferencesResponse getPreferences(UUID userId);
    UserPreferencesResponse updatePreferences(UUID userId, UserPreferencesRequest request);
    void updateNotificationPreferences(UUID userId, UserPreferencesRequest.NotificationPreferences preferences);
    void updatePrivacySettings(UUID userId, UserPreferencesRequest.PrivacySettings settings);
}

