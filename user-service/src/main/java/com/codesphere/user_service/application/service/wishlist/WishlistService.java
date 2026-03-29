package com.codesphere.user_service.application.service.wishlist;

import com.codesphere.user_service.application.dto.request.wishlist.WishlistRequest;
import com.codesphere.user_service.application.dto.response.wishlist.WishlistResponse;
import com.codesphere.user_service.application.dto.request.wishlist.WishlistItemRequest;
import com.codesphere.user_service.application.dto.response.wishlist.WishlistItemResponse;
import java.util.List;
import java.util.UUID;

public interface WishlistService {
    WishlistResponse createWishlist(UUID userId, WishlistRequest request);
    WishlistResponse updateWishlist(UUID userId, UUID wishlistId, WishlistRequest request);
    void deleteWishlist(UUID userId, UUID wishlistId);
    List<WishlistResponse> getUserWishlists(UUID userId);
    WishlistResponse getWishlistById(UUID userId, UUID wishlistId);
    WishlistResponse getWishlistByShareToken(String shareToken);
    WishlistItemResponse addItemToWishlist(UUID userId, UUID wishlistId, WishlistItemRequest request);
    void removeItemFromWishlist(UUID userId, UUID wishlistId, UUID itemId);
    List<WishlistItemResponse> getWishlistItems(UUID userId, UUID wishlistId);
    String generateShareToken(UUID userId, UUID wishlistId);
}

