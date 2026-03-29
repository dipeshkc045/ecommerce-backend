package com.codesphere.user_service.application.dto.response.preferences;

import com.codesphere.user_service.domain.preferences.entity.UserPreferences;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPreferencesResponse {
    private String language;
    private String currency;
    private String timezone;
    private UserPreferences.Theme theme;
    private Boolean emailNotifications;
    private Boolean smsNotifications;
    private Boolean pushNotifications;
    private Boolean marketingEmails;
    private Boolean marketingSms;
    private Boolean profileVisibility;
    private Boolean showEmail;
    private Boolean showPhone;
}

