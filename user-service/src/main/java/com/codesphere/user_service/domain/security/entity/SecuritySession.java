package com.codesphere.user_service.domain.security.entity;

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
@Table(name = "security_sessions", indexes = {
    @Index(name = "idx_session_user_id", columnList = "user_id"),
    @Index(name = "idx_session_user_type", columnList = "user_type"),
    @Index(name = "idx_session_token", columnList = "token"),
    @Index(name = "idx_session_active", columnList = "is_active")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class SecuritySession {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_type", nullable = false)
    private UserType userType;

    @Column(nullable = false, unique = true)
    private String token; // JWT token or session token

    private String deviceId;
    private String deviceName;
    private String deviceType; // Mobile, Desktop, Tablet
    private String browser;
    private String operatingSystem;
    private String ipAddress;
    private String userAgent;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    private LocalDateTime expiresAt;
    private LocalDateTime lastActivityAt;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public enum UserType {
        CUSTOMER,
        MERCHANT
    }
}

