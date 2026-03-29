package com.codesphere.user_service.domain.security.repository;

import com.codesphere.user_service.domain.security.entity.SuspiciousActivity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface SuspiciousActivityRepository extends JpaRepository<SuspiciousActivity, UUID> {
    Page<SuspiciousActivity> findByUserIdOrderByDetectedAtDesc(UUID userId, Pageable pageable);
    Page<SuspiciousActivity> findByUserIdAndStatusOrderByDetectedAtDesc(UUID userId, SuspiciousActivity.Status status, Pageable pageable);
}

