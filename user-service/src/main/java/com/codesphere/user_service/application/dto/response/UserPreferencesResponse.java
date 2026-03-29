package com.codesphere.user_service.application.dto.response;

import com.codesphere.user_service.domain.UserPreferences;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserPreferencesResponse {

    private Long id;
    private Boolean emailNotifications;
    private Boolean smsNotifications;
    private Boolean pushNotifications;
    private Boolean marketingEmails;
    private String language;
    private String timezone;
    private String currency;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static UserPreferencesResponse from(UserPreferences preferences) {
        UserPreferencesResponse response = new UserPreferencesResponse();
        response.setId(preferences.getId());
        response.setEmailNotifications(preferences.getEmailNotifications());
        response.setSmsNotifications(preferences.getSmsNotifications());
        response.setPushNotifications(preferences.getPushNotifications());
        response.setMarketingEmails(preferences.getMarketingEmails());
        response.setLanguage(preferences.getLanguage());
        response.setTimezone(preferences.getTimezone());
        response.setCurrency(preferences.getCurrency());
        response.setCreatedAt(preferences.getCreatedAt());
        response.setUpdatedAt(preferences.getUpdatedAt());
        return response;
    }
}