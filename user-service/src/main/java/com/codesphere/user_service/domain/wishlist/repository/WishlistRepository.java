package com.codesphere.user_service.domain.wishlist.repository;

import com.codesphere.user_service.domain.wishlist.entity.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WishlistRepository extends JpaRepository<Wishlist, UUID> {
    List<Wishlist> findByUserId(UUID userId);
    Optional<Wishlist> findByUserIdAndIsDefaultTrue(UUID userId);
    Optional<Wishlist> findByShareToken(String shareToken);
}

