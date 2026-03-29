package com.codesphere.user_service.domain.security.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "login_history", indexes = {
    @Index(name = "idx_login_user_id", columnList = "user_id"),
    @Index(name = "idx_login_user_type", columnList = "user_type"),
    @Index(name = "idx_login_timestamp", columnList = "login_timestamp")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class LoginHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_type", nullable = false)
    private UserType userType;

    @Column(nullable = false)
    private LocalDateTime loginTimestamp;

    private String ipAddress;
    private String deviceId;
    private String deviceName;
    private String deviceType;
    private String browser;
    private String operatingSystem;
    private String userAgent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LoginStatus status;

    private String failureReason;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public enum UserType {
        CUSTOMER,
        MERCHANT
    }

    public enum LoginStatus {
        SUCCESS,
        FAILED,
        BLOCKED,
        SUSPICIOUS
    }
}

