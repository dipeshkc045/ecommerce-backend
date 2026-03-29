package com.codesphere.user_service.domain.loyalty.repository;

import com.codesphere.user_service.domain.loyalty.entity.LoyaltyPoints;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface LoyaltyPointsRepository extends JpaRepository<LoyaltyPoints, UUID> {
    Optional<LoyaltyPoints> findByUserId(UUID userId);
    Optional<LoyaltyPoints> findByReferralCode(String referralCode);
}

