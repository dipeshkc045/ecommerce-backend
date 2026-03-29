package com.codesphere.user_service.application.service.preferences.impl;

import com.codesphere.user_service.application.dto.request.preferences.UserPreferencesRequest;
import com.codesphere.user_service.application.dto.response.preferences.UserPreferencesResponse;
import com.codesphere.user_service.domain.preferences.entity.UserPreferences;
import com.codesphere.user_service.domain.preferences.repository.UserPreferencesRepository;
import com.codesphere.user_service.infrastructure.mybatis.mapper.UserPreferencesReadMapper;
import com.codesphere.user_service.application.service.preferences.UserPreferencesService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserPreferencesServiceImpl implements UserPreferencesService {
    private final UserPreferencesRepository userPreferencesRepository;
    private final UserPreferencesReadMapper userPreferencesReadMapper;

    @Override
    public UserPreferencesResponse getPreferences(UUID userId) {
        UserPreferences preferences = getOrCreatePreferences(userId);
        return mapToResponse(preferences);
    }

    @Override
    @Transactional
    public UserPreferencesResponse updatePreferences(UUID userId, UserPreferencesRequest request) {
        UserPreferences preferences = getOrCreatePreferences(userId);

        if (request.notifications() != null) {
            updateNotificationPreferencesFields(preferences, request.notifications());
        }

        if (request.privacy() != null) {
            updatePrivacySettingsFields(preferences, request.privacy());
        }

        if (request.language() != null)
            preferences.setLanguage(request.language());
        if (request.currency() != null)
            preferences.setCurrency(request.currency());
        if (request.timezone() != null)
            preferences.setTimezone(request.timezone());
        if (request.theme() != null)
            preferences.setTheme(request.theme());

        preferences = userPreferencesRepository.save(Objects.requireNonNull(preferences));
        return mapToResponse(preferences);
    }

    @Override
    @Transactional
    public void updateNotificationPreferences(UUID userId, UserPreferencesRequest.NotificationPreferences preferences) {
        UserPreferences userPreferences = getOrCreatePreferences(userId);

        if (preferences.emailNotifications() != null)
            userPreferences.setEmailNotifications(preferences.emailNotifications());
        if (preferences.smsNotifications() != null)
            userPreferences.setSmsNotifications(preferences.smsNotifications());
        if (preferences.pushNotifications() != null)
            userPreferences.setPushNotifications(preferences.pushNotifications());
        if (preferences.marketingEmails() != null)
            userPreferences.setMarketingEmails(preferences.marketingEmails());
        if (preferences.marketingSms() != null)
            userPreferences.setMarketingSms(preferences.marketingSms());

        userPreferencesRepository.save(Objects.requireNonNull(userPreferences));
    }

    @Override
    @Transactional
    public void updatePrivacySettings(UUID userId, UserPreferencesRequest.PrivacySettings settings) {
        UserPreferences userPreferences = getOrCreatePreferences(userId);

        if (settings.profileVisibility() != null)
            userPreferences.setProfileVisibility(settings.profileVisibility());
        if (settings.showEmail() != null)
            userPreferences.setShowEmail(settings.showEmail());
        if (settings.showPhone() != null)
            userPreferences.setShowPhone(settings.showPhone());

        userPreferencesRepository.save(Objects.requireNonNull(userPreferences));
    }

    private void updateNotificationPreferencesFields(UserPreferences preferences,
            UserPreferencesRequest.NotificationPreferences notificationPreferences) {
        if (notificationPreferences.emailNotifications() != null)
            preferences.setEmailNotifications(notificationPreferences.emailNotifications());
        if (notificationPreferences.smsNotifications() != null)
            preferences.setSmsNotifications(notificationPreferences.smsNotifications());
        if (notificationPreferences.pushNotifications() != null)
            preferences.setPushNotifications(notificationPreferences.pushNotifications());
        if (notificationPreferences.marketingEmails() != null)
            preferences.setMarketingEmails(notificationPreferences.marketingEmails());
        if (notificationPreferences.marketingSms() != null)
            preferences.setMarketingSms(notificationPreferences.marketingSms());
    }

    private void updatePrivacySettingsFields(UserPreferences preferences,
            UserPreferencesRequest.PrivacySettings privacySettings) {
        if (privacySettings.profileVisibility() != null)
            preferences.setProfileVisibility(privacySettings.profileVisibility());
        if (privacySettings.showEmail() != null)
            preferences.setShowEmail(privacySettings.showEmail());
        if (privacySettings.showPhone() != null)
            preferences.setShowPhone(privacySettings.showPhone());
    }

    private UserPreferences initializeUserPreferences(UUID userId) {
        UserPreferences preferences = new UserPreferences();
        preferences.setUserId(userId);
        preferences.setLanguage("en");
        preferences.setCurrency("USD");
        preferences.setTimezone("UTC");
        preferences.setTheme(UserPreferences.Theme.LIGHT);
        return userPreferencesRepository.save(Objects.requireNonNull(preferences));
    }

    private UserPreferencesResponse mapToResponse(UserPreferences preferences) {
        return UserPreferencesResponse.builder()
                .language(preferences.getLanguage())
                .currency(preferences.getCurrency())
                .timezone(preferences.getTimezone())
                .theme(preferences.getTheme())
                .emailNotifications(preferences.getEmailNotifications())
                .smsNotifications(preferences.getSmsNotifications())
                .pushNotifications(preferences.getPushNotifications())
                .marketingEmails(preferences.getMarketingEmails())
                .marketingSms(preferences.getMarketingSms())
                .profileVisibility(preferences.getProfileVisibility())
                .showEmail(preferences.getShowEmail())
                .showPhone(preferences.getShowPhone())
                .build();
    }

    private UserPreferences getOrCreatePreferences(UUID userId) {
        UserPreferences preferences = userPreferencesReadMapper.findByUserId(userId);
        if (preferences == null) {
            return initializeUserPreferences(userId);
        }
        return preferences;
    }
}