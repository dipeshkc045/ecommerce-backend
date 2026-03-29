package com.codesphere.user_service.application.service.loyalty.impl;

import com.codesphere.user_service.application.dto.response.loyalty.LoyaltyPointsResponse;
import com.codesphere.user_service.application.dto.response.loyalty.LoyaltyTransactionResponse;
import com.codesphere.user_service.domain.loyalty.entity.LoyaltyPoints;
import com.codesphere.user_service.domain.loyalty.entity.LoyaltyTransaction;
import com.codesphere.user_service.shared.exception.ResourceNotFoundException;
import com.codesphere.user_service.domain.loyalty.repository.LoyaltyPointsRepository;
import com.codesphere.user_service.domain.loyalty.repository.LoyaltyTransactionRepository;
import com.codesphere.user_service.infrastructure.mybatis.mapper.LoyaltyPointsReadMapper;
import com.codesphere.user_service.infrastructure.mybatis.mapper.LoyaltyTransactionReadMapper;
import com.codesphere.user_service.application.service.loyalty.LoyaltyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class LoyaltyServiceImpl implements LoyaltyService {
    private final LoyaltyPointsRepository loyaltyPointsRepository;
    private final LoyaltyTransactionRepository loyaltyTransactionRepository;
    private final LoyaltyPointsReadMapper loyaltyPointsReadMapper;
    private final LoyaltyTransactionReadMapper loyaltyTransactionReadMapper;

    @Override
    public LoyaltyPointsResponse getUserLoyaltyPoints(UUID userId) {
        LoyaltyPoints points = getOrCreatePoints(userId);
        return mapToResponse(points);
    }

    @Override
    @Transactional
    public void earnPoints(UUID userId, BigDecimal points, String description, String referenceId) {
        LoyaltyPoints loyaltyPoints = getOrCreatePoints(userId);

        loyaltyPoints.setCurrentBalance(loyaltyPoints.getCurrentBalance().add(points));
        loyaltyPoints.setTotalEarned(loyaltyPoints.getTotalEarned().add(points));
        loyaltyPoints = loyaltyPointsRepository.save(loyaltyPoints);

        createTransaction(userId, LoyaltyTransaction.TransactionType.EARNED, points, description, referenceId);
        updateTier(userId);
    }

    @Override
    @Transactional
    public void redeemPoints(UUID userId, BigDecimal points, String description, String referenceId) {
        LoyaltyPoints loyaltyPoints = getPointsOrThrow(userId);

        if (loyaltyPoints.getCurrentBalance().compareTo(points) < 0) {
            throw new RuntimeException("Insufficient points");
        }

        loyaltyPoints.setCurrentBalance(loyaltyPoints.getCurrentBalance().subtract(points));
        loyaltyPoints.setTotalRedeemed(loyaltyPoints.getTotalRedeemed().add(points));
        loyaltyPointsRepository.save(loyaltyPoints);

        createTransaction(userId, LoyaltyTransaction.TransactionType.REDEEMED, points.negate(), description, referenceId);
    }

    @Override
    @SuppressWarnings("null")
    public Page<LoyaltyTransactionResponse> getTransactionHistory(UUID userId, Pageable pageable) {
        long total = loyaltyTransactionReadMapper.countByUserId(userId);
        List<LoyaltyTransaction> transactions = java.util.Objects.requireNonNullElseGet(
            loyaltyTransactionReadMapper.findByUserId(userId, pageable.getPageSize(), pageable.getOffset()),
            List::of);
        return new PageImpl<>(
            transactions,
                pageable,
                total
        ).map(this::mapToTransactionResponse);
    }

    @Override
    @Transactional
    public String generateReferralCode(UUID userId) {
        LoyaltyPoints loyaltyPoints = getOrCreatePoints(userId);

        if (loyaltyPoints.getReferralCode() == null) {
            String referralCode = "REF" + userId.toString().substring(0, 8).toUpperCase();
            loyaltyPoints.setReferralCode(referralCode);
            loyaltyPointsRepository.save(loyaltyPoints);
            return referralCode;
        }
        return loyaltyPoints.getReferralCode();
    }

    @Override
    @Transactional
    public void processReferral(UUID referrerId, UUID referredUserId) {
        LoyaltyPoints referrerPoints = getOrCreatePoints(referrerId);

        referrerPoints.setReferralCount(referrerPoints.getReferralCount() + 1);
        // Award points for referral
        earnPoints(referrerId, BigDecimal.valueOf(100), "Referral bonus", referredUserId.toString());
        loyaltyPointsRepository.save(referrerPoints);
    }

    @Override
    @Transactional
    public void updateTier(UUID userId) {
        LoyaltyPoints loyaltyPoints = getPointsOrThrow(userId);

        BigDecimal totalEarned = loyaltyPoints.getTotalEarned();
        LoyaltyPoints.Tier newTier;

        if (totalEarned.compareTo(BigDecimal.valueOf(10000)) >= 0) {
            newTier = LoyaltyPoints.Tier.PLATINUM;
        } else if (totalEarned.compareTo(BigDecimal.valueOf(5000)) >= 0) {
            newTier = LoyaltyPoints.Tier.GOLD;
        } else if (totalEarned.compareTo(BigDecimal.valueOf(1000)) >= 0) {
            newTier = LoyaltyPoints.Tier.SILVER;
        } else {
            newTier = LoyaltyPoints.Tier.BRONZE;
        }

        if (newTier != loyaltyPoints.getTier()) {
            loyaltyPoints.setTier(newTier);
            loyaltyPointsRepository.save(loyaltyPoints);
        }
    }

    private LoyaltyPoints getOrCreatePoints(UUID userId) {
        LoyaltyPoints points = loyaltyPointsReadMapper.findByUserId(userId);
        if (points == null) {
            return initializeLoyaltyPoints(userId);
        }
        return points;
    }

    private LoyaltyPoints getPointsOrThrow(UUID userId) {
        LoyaltyPoints points = loyaltyPointsReadMapper.findByUserId(userId);
        if (points == null) {
            throw new ResourceNotFoundException("LoyaltyPoints", userId.toString());
        }
        return points;
    }

    private LoyaltyPoints initializeLoyaltyPoints(UUID userId) {
        LoyaltyPoints points = new LoyaltyPoints();
        points.setUserId(userId);
        points.setCurrentBalance(BigDecimal.ZERO);
        points.setTotalEarned(BigDecimal.ZERO);
        points.setTotalRedeemed(BigDecimal.ZERO);
        points.setTier(LoyaltyPoints.Tier.BRONZE);
        points.setReferralCount(0);
        return loyaltyPointsRepository.save(points);
    }

    private void createTransaction(UUID userId, LoyaltyTransaction.TransactionType type, BigDecimal points, String description, String referenceId) {
        LoyaltyTransaction transaction = new LoyaltyTransaction();
        transaction.setUserId(userId);
        transaction.setType(type);
        transaction.setPoints(points);
        transaction.setDescription(description);
        transaction.setReferenceId(referenceId);
        transaction.setTransactionTimestamp(LocalDateTime.now());
        loyaltyTransactionRepository.save(transaction);
    }

    private LoyaltyPointsResponse mapToResponse(LoyaltyPoints points) {
        return LoyaltyPointsResponse.builder()
                .userId(points.getUserId())
                .currentBalance(points.getCurrentBalance())
                .totalEarned(points.getTotalEarned())
                .totalRedeemed(points.getTotalRedeemed())
                .tier(points.getTier())
                .referralCode(points.getReferralCode())
                .referralCount(points.getReferralCount())
                .build();
    }

    private LoyaltyTransactionResponse mapToTransactionResponse(LoyaltyTransaction transaction) {
        return LoyaltyTransactionResponse.builder()
                .id(transaction.getId())
                .type(transaction.getType())
                .points(transaction.getPoints())
                .description(transaction.getDescription())
                .referenceId(transaction.getReferenceId())
                .transactionTimestamp(transaction.getTransactionTimestamp())
                .build();
    }
}

