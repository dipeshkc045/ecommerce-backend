package com.codesphere.user_service.domain.user.repository;

import com.codesphere.user_service.domain.user.entity.Merchant;
import org.springframework.data.jpa.repository.JpaRepository; // <- correct import
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface MerchantRepository extends JpaRepository<Merchant, UUID> {
    Optional<Merchant> findByEmail(String email);
    Optional<Merchant> findByPhone(String phone);
    Optional<Merchant> findByKeycloakId(String keycloakId);
    Optional<Merchant> findByTaxId(String taxId);
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);
    boolean existsByTaxId(String taxId);
    boolean existsByKeycloakId(String keycloakId);
}
