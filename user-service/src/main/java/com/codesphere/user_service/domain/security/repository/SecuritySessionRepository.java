package com.codesphere.user_service.domain.security.repository;

import com.codesphere.user_service.domain.security.entity.SecuritySession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SecuritySessionRepository extends JpaRepository<SecuritySession, UUID> {
    List<SecuritySession> findByUserIdAndUserTypeAndIsActiveTrue(UUID userId, SecuritySession.UserType userType);
    Optional<SecuritySession> findByToken(String token);
    void deleteByUserIdAndUserType(UUID userId, SecuritySession.UserType userType);
}

