package com.codesphere.user_service.domain.user.entity;

import com.codesphere.user_service.domain.common.AccountStatus;
import com.codesphere.user_service.domain.common.KycStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "merchants", indexes = {
    @Index(name = "idx_merchant_email", columnList = "email", unique = true),
    @Index(name = "idx_merchant_phone", columnList = "phone", unique = true),
    @Index(name = "idx_merchant_business_name", columnList = "business_name"),
    @Index(name = "idx_merchant_tax_id", columnList = "tax_id", unique = true),
    @Index(name = "idx_merchant_keycloak_id", columnList = "keycloak_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Merchant {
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

    @Column(nullable = false)
    private String businessName;

    @Column(unique = true)
    private String taxId;

    private String businessAddress;
    private String businessCity;
    private String businessState;
    private String businessCountry;
    private String businessZipCode;

    private String bankAccountNumber;
    private String bankName;
    private String bankIfscCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private KycStatus kycStatus = KycStatus.PENDING;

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

    private String kycDocumentPath;
    private String kycRejectionReason;

    private LocalDateTime lastLoginAt;
    private String lastLoginIp;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

}

