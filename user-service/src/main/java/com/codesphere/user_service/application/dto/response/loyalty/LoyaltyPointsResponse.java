package com.codesphere.user_service.application.dto.response.loyalty;

import com.codesphere.user_service.domain.loyalty.entity.LoyaltyPoints;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoyaltyPointsResponse {
    private UUID userId;
    private BigDecimal currentBalance;
    private BigDecimal totalEarned;
    private BigDecimal totalRedeemed;
    private LoyaltyPoints.Tier tier;
    private String referralCode;
    private Integer referralCount;
}

