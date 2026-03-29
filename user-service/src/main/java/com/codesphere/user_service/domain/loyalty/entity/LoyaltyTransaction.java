package com.codesphere.user_service.domain.loyalty.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "loyalty_transactions", indexes = {
    @Index(name = "idx_loyalty_txn_user_id", columnList = "user_id"),
    @Index(name = "idx_loyalty_txn_type", columnList = "transaction_type"),
    @Index(name = "idx_loyalty_txn_timestamp", columnList = "transaction_timestamp")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class LoyaltyTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false)
    private TransactionType type;

    @Column(nullable = false)
    private BigDecimal points;

    private String description;
    private String referenceId; // Order ID, referral ID, etc.

    @Column(nullable = false)
    private LocalDateTime transactionTimestamp;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public enum TransactionType {
        EARNED,
        REDEEMED,
        EXPIRED,
        ADJUSTED
    }
}

