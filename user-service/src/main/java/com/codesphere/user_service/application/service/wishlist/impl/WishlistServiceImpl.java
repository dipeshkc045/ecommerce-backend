package com.codesphere.user_service.application.service.wishlist.impl;

import com.codesphere.user_service.application.dto.request.wishlist.WishlistItemRequest;
import com.codesphere.user_service.application.dto.response.wishlist.WishlistItemResponse;
import com.codesphere.user_service.application.dto.request.wishlist.WishlistRequest;
import com.codesphere.user_service.application.dto.response.wishlist.WishlistResponse;
import com.codesphere.user_service.domain.wishlist.entity.Wishlist;
import com.codesphere.user_service.domain.wishlist.entity.WishlistItem;
import com.codesphere.user_service.shared.exception.ResourceNotFoundException;
import com.codesphere.user_service.domain.wishlist.repository.WishlistItemRepository;
import com.codesphere.user_service.domain.wishlist.repository.WishlistRepository;
import com.codesphere.user_service.infrastructure.mybatis.mapper.WishlistItemReadMapper;
import com.codesphere.user_service.infrastructure.mybatis.mapper.WishlistReadMapper;
import com.codesphere.user_service.application.service.wishlist.WishlistService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class WishlistServiceImpl implements WishlistService {
    private final WishlistRepository wishlistRepository;
    private final WishlistItemRepository wishlistItemRepository;
    private final WishlistReadMapper wishlistReadMapper;
    private final WishlistItemReadMapper wishlistItemReadMapper;
    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    @Transactional
    public WishlistResponse createWishlist(UUID userId, WishlistRequest request) {
        Wishlist wishlist = new Wishlist();
        wishlist.setUserId(userId);
        wishlist.setName(request.getName());
        wishlist.setDescription(request.getDescription());
        wishlist.setIsShared(request.getIsShared() != null ? request.getIsShared() : false);
        wishlist.setIsDefault(request.getIsDefault() != null ? request.getIsDefault() : false);

        wishlist = wishlistRepository.save(wishlist);
        return mapToResponse(wishlist);
    }

    @Override
    @Transactional
    public WishlistResponse updateWishlist(UUID userId, UUID wishlistId, WishlistRequest request) {
        Wishlist wishlist = getWishlist(wishlistId);

        if (!wishlist.getUserId().equals(userId)) {
            throw new ResourceNotFoundException("Wishlist", wishlistId.toString());
        }

        if (request.getName() != null) wishlist.setName(request.getName());
        if (request.getDescription() != null) wishlist.setDescription(request.getDescription());
        if (request.getIsShared() != null) wishlist.setIsShared(request.getIsShared());
        if (request.getIsDefault() != null) wishlist.setIsDefault(request.getIsDefault());

        wishlist = wishlistRepository.save(wishlist);
        return mapToResponse(wishlist);
    }

    @Override
    @Transactional
    public void deleteWishlist(UUID userId, UUID wishlistId) {
        Wishlist wishlist = getWishlist(wishlistId);

        if (!wishlist.getUserId().equals(userId)) {
            throw new ResourceNotFoundException("Wishlist", wishlistId.toString());
        }

        // Delete all items in the wishlist first
        wishlistItemRepository.deleteByWishlistId(wishlistId);
        wishlistRepository.delete(wishlist);
    }

    @Override
    public List<WishlistResponse> getUserWishlists(UUID userId) {
        List<Wishlist> wishlists = wishlistReadMapper.findByUserId(userId);
        return wishlists.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public WishlistResponse getWishlistById(UUID userId, UUID wishlistId) {
        Wishlist wishlist = getWishlist(wishlistId);

        // Check if user has permission to view (owner or shared wishlist)
        if (!wishlist.getUserId().equals(userId) && !wishlist.getIsShared()) {
            throw new ResourceNotFoundException("Wishlist", wishlistId.toString());
        }

        return mapToResponse(wishlist);
    }

    @Override
    public WishlistResponse getWishlistByShareToken(String shareToken) {
        Wishlist wishlist = wishlistReadMapper.findByShareToken(shareToken);
        if (wishlist == null) {
            throw new ResourceNotFoundException("Wishlist", "shareToken: " + shareToken);
        }

        if (!wishlist.getIsShared()) {
            throw new ResourceNotFoundException("Wishlist", "shareToken: " + shareToken);
        }

        return mapToResponse(wishlist);
    }

    @Override
    @Transactional
    public WishlistItemResponse addItemToWishlist(UUID userId, UUID wishlistId, WishlistItemRequest request) {
        Wishlist wishlist = getWishlist(wishlistId);

        if (!wishlist.getUserId().equals(userId)) {
            throw new ResourceNotFoundException("Wishlist", wishlistId.toString());
        }

        WishlistItem item = new WishlistItem();
        item.setWishlistId(wishlistId);
        item.setProductId(request.getProductId());
        item.setProductName(request.getProductName());
        item.setProductImageUrl(request.getProductImageUrl());
        item.setPriceAtAdded(request.getPriceAtAdded());
        item.setCurrentPrice(request.getCurrentPrice());
        item.setPriceDropAlertEnabled(request.getPriceDropAlertEnabled() != null ? request.getPriceDropAlertEnabled() : true);
        item.setBackInStockAlertEnabled(request.getBackInStockAlertEnabled() != null ? request.getBackInStockAlertEnabled() : true);

        item = wishlistItemRepository.save(item);
        return mapToItemResponse(item);
    }

    @Override
    @Transactional
    public void removeItemFromWishlist(UUID userId, UUID wishlistId, UUID itemId) {
        Wishlist wishlist = getWishlist(wishlistId);

        if (!wishlist.getUserId().equals(userId)) {
            throw new ResourceNotFoundException("Wishlist", wishlistId.toString());
        }

        WishlistItem item = getWishlistItem(itemId);

        if (!item.getWishlistId().equals(wishlistId)) {
            throw new ResourceNotFoundException("WishlistItem", itemId.toString());
        }

        wishlistItemRepository.delete(item);
    }

    @Override
    public List<WishlistItemResponse> getWishlistItems(UUID userId, UUID wishlistId) {
        Wishlist wishlist = getWishlist(wishlistId);

        // Check if user has permission to view (owner or shared wishlist)
        if (!wishlist.getUserId().equals(userId) && !wishlist.getIsShared()) {
            throw new ResourceNotFoundException("Wishlist", wishlistId.toString());
        }

        List<WishlistItem> items = wishlistItemReadMapper.findByWishlistId(wishlistId);
        return items.stream()
                .map(this::mapToItemResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public String generateShareToken(UUID userId, UUID wishlistId) {
        Wishlist wishlist = getWishlist(wishlistId);

        if (!wishlist.getUserId().equals(userId)) {
            throw new ResourceNotFoundException("Wishlist", wishlistId.toString());
        }

        String shareToken = generateRandomToken();
        wishlist.setShareToken(shareToken);
        wishlistRepository.save(wishlist);

        return shareToken;
    }

    private String generateRandomToken() {
        StringBuilder token = new StringBuilder();
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        for (int i = 0; i < 32; i++) {
            token.append(characters.charAt(secureRandom.nextInt(characters.length())));
        }
        return token.toString();
    }

    private Wishlist getWishlist(UUID wishlistId) {
        Wishlist wishlist = wishlistReadMapper.findById(wishlistId);
        if (wishlist == null) {
            throw new ResourceNotFoundException("Wishlist", wishlistId.toString());
        }
        return wishlist;
    }

    private WishlistItem getWishlistItem(UUID itemId) {
        WishlistItem item = wishlistItemReadMapper.findById(itemId);
        if (item == null) {
            throw new ResourceNotFoundException("WishlistItem", itemId.toString());
        }
        return item;
    }

    private WishlistResponse mapToResponse(Wishlist wishlist) {
        return WishlistResponse.builder()
                .id(wishlist.getId())
                .userId(wishlist.getUserId())
                .name(wishlist.getName())
                .description(wishlist.getDescription())
                .isShared(wishlist.getIsShared())
                .shareToken(wishlist.getShareToken())
                .isDefault(wishlist.getIsDefault())
                .createdAt(wishlist.getCreatedAt())
                .updatedAt(wishlist.getUpdatedAt())
                .build();
    }

    private WishlistItemResponse mapToItemResponse(WishlistItem item) {
        return WishlistItemResponse.builder()
                .id(item.getId())
                .wishlistId(item.getWishlistId())
                .productId(item.getProductId())
                .productName(item.getProductName())
                .productImageUrl(item.getProductImageUrl())
                .priceAtAdded(item.getPriceAtAdded())
                .currentPrice(item.getCurrentPrice())
                .priceDropAlertEnabled(item.getPriceDropAlertEnabled())
                .backInStockAlertEnabled(item.getBackInStockAlertEnabled())
                .priceDropAlertSentAt(item.getPriceDropAlertSentAt())
                .backInStockAlertSentAt(item.getBackInStockAlertSentAt())
                .createdAt(item.getCreatedAt())
                .updatedAt(item.getUpdatedAt())
                .build();
    }
}