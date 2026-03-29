package com.codesphere.user_service.domain.user.entity;

import com.codesphere.user_service.domain.common.AccountStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "customers", indexes = {
    @Index(name = "idx_customer_email", columnList = "email", unique = true),
    @Index(name = "idx_customer_phone", columnList = "phone", unique = true),
    @Index(name = "idx_customer_keycloak_id", columnList = "keycloak_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false, unique = true)
    private String phone;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(nullable = false)
    private String passwordHash;

    @Column(unique = true)
    private String keycloakId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus status = AccountStatus.PENDING_VERIFICATION;

    @Column(nullable = false)
    private Boolean emailVerified = false;

    @Column(nullable = false)
    private Boolean phoneVerified = false;

    private String emailVerificationToken;
    private String phoneVerificationOtp;
    private LocalDateTime phoneVerificationOtpExpiry;

    private LocalDateTime lastLoginAt;
    private String lastLoginIp;

    // Profile fields
    private LocalDate dateOfBirth;
    private String profilePictureUrl;
    private String gender;
    private String preferredLanguage;
    private String preferredCurrency;
    private String timezone;
    
    // Communication preferences
    private Boolean emailNotificationsEnabled = true;
    private Boolean smsNotificationsEnabled = true;
    private Boolean pushNotificationsEnabled = true;
    private Boolean marketingEmailsEnabled = false;
    private Boolean marketingSmsEnabled = false;
    
    // Privacy & GDPR
    private Boolean privacyPolicyAccepted = false;
    private LocalDateTime privacyPolicyAcceptedAt;
    private Boolean cookieConsentGiven = false;
    private LocalDateTime cookieConsentGivenAt;
    private Boolean dataProcessingConsent = false;
    
    // MFA
    private Boolean mfaEnabled = false;
    private String mfaSecret;
    private String mfaBackupCodes; // JSON array of backup codes
    
    // OAuth
    private String googleId;
    private String facebookId;
    private String appleId;
    
    // Account management
    private LocalDateTime deactivatedAt;
    private String deactivationReason;
    private LocalDateTime deletedAt;
    private Boolean deleted = false;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;


}

