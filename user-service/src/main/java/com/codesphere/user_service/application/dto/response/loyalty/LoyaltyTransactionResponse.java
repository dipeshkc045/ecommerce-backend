package com.codesphere.user_service.application.dto.response.loyalty;

import com.codesphere.user_service.domain.loyalty.entity.LoyaltyTransaction;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoyaltyTransactionResponse {
    private UUID id;
    private LoyaltyTransaction.TransactionType type;
    private BigDecimal points;
    private String description;
    private String referenceId;
    private LocalDateTime transactionTimestamp;
}

