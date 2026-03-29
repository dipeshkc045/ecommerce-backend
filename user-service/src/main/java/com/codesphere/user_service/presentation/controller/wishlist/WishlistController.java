package com.codesphere.user_service.presentation.controller.wishlist;

import com.codesphere.user_service.application.dto.common.GlobalApiResponse;
import com.codesphere.user_service.shared.constant.MessageKeys;
import com.codesphere.user_service.application.dto.request.wishlist.WishlistRequest;
import com.codesphere.user_service.application.dto.response.wishlist.WishlistResponse;
import com.codesphere.user_service.application.dto.request.wishlist.WishlistItemRequest;
import com.codesphere.user_service.application.dto.response.wishlist.WishlistItemResponse;
import com.codesphere.user_service.application.service.wishlist.WishlistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/wishlists")
@RequiredArgsConstructor
@Tag(name = "Wishlist", description = "Wishlist management APIs")
public class WishlistController {
    private final WishlistService wishlistService;

    @PostMapping
    @Operation(summary = "Create wishlist", description = "Creates a new wishlist for the authenticated user")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Wishlist created successfully", content = {
                    @Content(mediaType = "application/json", schema = @Schema(implementation = WishlistResponse.class)) }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input data", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<WishlistResponse>> createWishlist(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody WishlistRequest request) {
        UUID userId = UUID.fromString(jwt.getSubject());
        WishlistResponse response = wishlistService.createWishlist(userId, request);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.WISHLIST_CREATED, response));
    }

    @PutMapping("/{wishlistId}")
    @Operation(summary = "Update wishlist", description = "Updates an existing wishlist for the authenticated user")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Wishlist updated successfully", content = {
                    @Content(mediaType = "application/json", schema = @Schema(implementation = WishlistResponse.class)) }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input data", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Wishlist not found", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<WishlistResponse>> updateWishlist(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID wishlistId,
            @Valid @RequestBody WishlistRequest request) {
        UUID userId = UUID.fromString(jwt.getSubject());
        WishlistResponse response = wishlistService.updateWishlist(userId, wishlistId, request);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.WISHLIST_UPDATED, response));
    }

    @DeleteMapping("/{wishlistId}")
    @Operation(summary = "Delete wishlist", description = "Deletes a wishlist for the authenticated user")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Wishlist deleted successfully", content = {
                    @Content(mediaType = "application/json") }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Wishlist not found", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<Void>> deleteWishlist(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID wishlistId) {
        UUID userId = UUID.fromString(jwt.getSubject());
        wishlistService.deleteWishlist(userId, wishlistId);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.WISHLIST_DELETED, null));
    }

    @GetMapping
    @Operation(summary = "Get user wishlists", description = "Retrieves all wishlists for the authenticated user")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Wishlists retrieved successfully", content = {
                    @Content(mediaType = "application/json", schema = @Schema(implementation = WishlistResponse.class)) }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<List<WishlistResponse>>> getUserWishlists(@AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        List<WishlistResponse> response = wishlistService.getUserWishlists(userId);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.WISHLIST_LIST_FETCHED, response));
    }

    @GetMapping("/{wishlistId}")
    @Operation(summary = "Get wishlist by ID", description = "Retrieves a specific wishlist for the authenticated user")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Wishlist retrieved successfully", content = {
                    @Content(mediaType = "application/json", schema = @Schema(implementation = WishlistResponse.class)) }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Wishlist not found", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<WishlistResponse>> getWishlistById(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID wishlistId) {
        UUID userId = UUID.fromString(jwt.getSubject());
        WishlistResponse response = wishlistService.getWishlistById(userId, wishlistId);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.WISHLIST_FETCHED, response));
    }

    @GetMapping("/shared/{shareToken}")
    @Operation(summary = "Get wishlist by share token", description = "Retrieves a wishlist using a share token")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Wishlist retrieved successfully", content = {
                    @Content(mediaType = "application/json", schema = @Schema(implementation = WishlistResponse.class)) }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Wishlist not found", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<WishlistResponse>> getWishlistByShareToken(@PathVariable String shareToken) {
        WishlistResponse response = wishlistService.getWishlistByShareToken(shareToken);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.WISHLIST_FETCHED, response));
    }

    @PostMapping("/{wishlistId}/items")
    @Operation(summary = "Add item to wishlist", description = "Adds an item to a wishlist")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Item added successfully", content = {
                    @Content(mediaType = "application/json", schema = @Schema(implementation = WishlistItemResponse.class)) }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input data", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Wishlist not found", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<WishlistItemResponse>> addItemToWishlist(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID wishlistId,
            @Valid @RequestBody WishlistItemRequest request) {
        UUID userId = UUID.fromString(jwt.getSubject());
        WishlistItemResponse response = wishlistService.addItemToWishlist(userId, wishlistId, request);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.WISHLIST_ITEM_ADDED, response));
    }

    @DeleteMapping("/{wishlistId}/items/{itemId}")
    @Operation(summary = "Remove item from wishlist", description = "Removes an item from a wishlist")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Item removed successfully", content = {
                    @Content(mediaType = "application/json") }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Wishlist or item not found", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<Void>> removeItemFromWishlist(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID wishlistId,
            @PathVariable UUID itemId) {
        UUID userId = UUID.fromString(jwt.getSubject());
        wishlistService.removeItemFromWishlist(userId, wishlistId, itemId);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.WISHLIST_ITEM_REMOVED, null));
    }

    @GetMapping("/{wishlistId}/items")
    @Operation(summary = "Get wishlist items", description = "Retrieves all items in a wishlist")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Wishlist items retrieved successfully", content = {
                    @Content(mediaType = "application/json", schema = @Schema(implementation = WishlistItemResponse.class)) }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Wishlist not found", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<List<WishlistItemResponse>>> getWishlistItems(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID wishlistId) {
        UUID userId = UUID.fromString(jwt.getSubject());
        List<WishlistItemResponse> response = wishlistService.getWishlistItems(userId, wishlistId);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.WISHLIST_FETCHED, response));
    }

    @PostMapping("/{wishlistId}/share")
    @Operation(summary = "Generate share token", description = "Generates a share token for a wishlist")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Share token generated successfully", content = {
                    @Content(mediaType = "application/json", schema = @Schema(implementation = String.class)) }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Wishlist not found", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<String>> generateShareToken(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID wishlistId) {
        UUID userId = UUID.fromString(jwt.getSubject());
        String response = wishlistService.generateShareToken(userId, wishlistId);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.WISHLIST_SHARE_TOKEN_GENERATED, response));
    }
}