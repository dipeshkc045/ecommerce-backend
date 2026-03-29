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
@Table(name = "suspicious_activities", indexes = {
    @Index(name = "idx_suspicious_user_id", columnList = "user_id"),
    @Index(name = "idx_suspicious_status", columnList = "status"),
    @Index(name = "idx_suspicious_timestamp", columnList = "detected_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class SuspiciousActivity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "activity_type", nullable = false)
    private ActivityType activityType;

    private String description;
    private String ipAddress;
    private String deviceId;
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.DETECTED;

    private String actionTaken;
    private LocalDateTime resolvedAt;
    private String resolvedBy;

    @Column(nullable = false)
    private LocalDateTime detectedAt;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public enum ActivityType {
        MULTIPLE_FAILED_LOGINS,
        UNUSUAL_LOCATION,
        UNUSUAL_DEVICE,
        RAPID_PASSWORD_CHANGE,
        SUSPICIOUS_TRANSACTION,
        ACCOUNT_TAKEOVER_ATTEMPT
    }

    public enum Status {
        DETECTED,
        INVESTIGATING,
        RESOLVED,
        FALSE_POSITIVE
    }
}

