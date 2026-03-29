package com.codesphere.user_service.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity(name = "UserPreferencesLegacy")
@Table(name = "user_preferences_legacy")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserPreferences {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "email_notifications", nullable = false)
    private Boolean emailNotifications;

    @Column(name = "sms_notifications", nullable = false)
    private Boolean smsNotifications;

    @Column(name = "push_notifications", nullable = false)
    private Boolean pushNotifications;

    @Column(name = "marketing_emails", nullable = false)
    private Boolean marketingEmails;

    @Column(name = "language", nullable = false)
    private String language;

    @Column(name = "timezone", nullable = false)
    private String timezone;

    @Column(name = "currency", nullable = false)
    private String currency;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (emailNotifications == null) {
            emailNotifications = true;
        }
        if (smsNotifications == null) {
            smsNotifications = false;
        }
        if (pushNotifications == null) {
            pushNotifications = true;
        }
        if (marketingEmails == null) {
            marketingEmails = false;
        }
        if (language == null) {
            language = "en";
        }
        if (timezone == null) {
            timezone = "UTC";
        }
        if (currency == null) {
            currency = "USD";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}