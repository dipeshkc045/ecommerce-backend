package com.codesphere.user_service.domain.security.repository;

import com.codesphere.user_service.domain.security.entity.LoginHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface LoginHistoryRepository extends JpaRepository<LoginHistory, UUID> {
    Page<LoginHistory> findByUserIdAndUserTypeOrderByLoginTimestampDesc(UUID userId, LoginHistory.UserType userType, Pageable pageable);
}

