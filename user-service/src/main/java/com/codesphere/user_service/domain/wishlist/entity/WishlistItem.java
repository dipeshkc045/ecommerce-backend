package com.codesphere.user_service.domain.wishlist.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "wishlist_items", indexes = {
    @Index(name = "idx_wishlist_item_wishlist_id", columnList = "wishlist_id"),
    @Index(name = "idx_wishlist_item_product_id", columnList = "product_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class WishlistItem {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "wishlist_id", nullable = false)
    private UUID wishlistId;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    private String productName;
    private String productImageUrl;
    private BigDecimal priceAtAdded;
    private BigDecimal currentPrice;

    private Boolean priceDropAlertEnabled = true;
    private Boolean backInStockAlertEnabled = true;

    private LocalDateTime priceDropAlertSentAt;
    private LocalDateTime backInStockAlertSentAt;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}

