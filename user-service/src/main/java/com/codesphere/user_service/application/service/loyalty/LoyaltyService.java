package com.codesphere.user_service.application.service.loyalty;

import com.codesphere.user_service.application.dto.response.loyalty.LoyaltyPointsResponse;
import com.codesphere.user_service.application.dto.response.loyalty.LoyaltyTransactionResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.math.BigDecimal;
import java.util.UUID;

public interface LoyaltyService {
    LoyaltyPointsResponse getUserLoyaltyPoints(UUID userId);
    void earnPoints(UUID userId, BigDecimal points, String description, String referenceId);
    void redeemPoints(UUID userId, BigDecimal points, String description, String referenceId);
    Page<LoyaltyTransactionResponse> getTransactionHistory(UUID userId, Pageable pageable);
    String generateReferralCode(UUID userId);
    void processReferral(UUID referrerId, UUID referredUserId);
    void updateTier(UUID userId);
}

