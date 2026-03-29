package com.codesphere.user_service.domain.address.repository;

import com.codesphere.user_service.domain.address.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AddressRepository extends JpaRepository<Address, UUID> {
    List<Address> findByUserIdAndUserType(UUID userId, Address.UserType userType);
    Optional<Address> findByUserIdAndUserTypeAndIsDefaultTrue(UUID userId, Address.UserType userType);
    List<Address> findByUserIdAndUserTypeAndIsActiveTrue(UUID userId, Address.UserType userType);
}

