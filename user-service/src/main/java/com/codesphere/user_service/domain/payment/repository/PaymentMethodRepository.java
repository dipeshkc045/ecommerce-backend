package com.codesphere.user_service.domain.payment.repository;

import com.codesphere.user_service.domain.payment.entity.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, UUID> {
    List<PaymentMethod> findByUserIdAndUserType(UUID userId, PaymentMethod.UserType userType);
    Optional<PaymentMethod> findByUserIdAndUserTypeAndIsDefaultTrue(UUID userId, PaymentMethod.UserType userType);
    List<PaymentMethod> findByUserIdAndUserTypeAndIsActiveTrue(UUID userId, PaymentMethod.UserType userType);
    Optional<PaymentMethod> findByToken(String token);
    List<PaymentMethod> findByExpiryDateAndIsActiveTrue(LocalDate expiryDate);
}