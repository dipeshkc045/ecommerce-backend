package com.codesphere.user_service.domain.loyalty.repository;

import com.codesphere.user_service.domain.loyalty.entity.LoyaltyTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface LoyaltyTransactionRepository extends JpaRepository<LoyaltyTransaction, UUID> {
    Page<LoyaltyTransaction> findByUserIdOrderByTransactionTimestampDesc(UUID userId, Pageable pageable);
}

