package com.codesphere.user_service.presentation.controller.loyalty;

import com.codesphere.user_service.application.dto.common.GlobalApiResponse;
import com.codesphere.user_service.application.dto.response.loyalty.LoyaltyPointsResponse;
import com.codesphere.user_service.application.dto.response.loyalty.LoyaltyTransactionResponse;
import com.codesphere.user_service.application.service.loyalty.LoyaltyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for loyalty and rewards operations.
 * Handles loyalty points, transactions, and referral codes.
 * 
 * @author CodeSphere Team
 * @version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/api/loyalty")
@RequiredArgsConstructor
@Tag(name = "Loyalty", description = "Loyalty and rewards management APIs for points, transactions, and referrals")
public class LoyaltyController {
    private final LoyaltyService loyaltyService;

    /**
     * Gets the loyalty points balance for the authenticated user.
     * 
     * @param jwt JWT token from authentication
     * @return Loyalty points response with balance and tier information
     */
    @GetMapping("/points")
    @Operation(
            summary = "Get loyalty points",
            description = "Retrieves the current loyalty points balance and tier information for the authenticated user."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Loyalty points retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = GlobalApiResponse.class)))
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<GlobalApiResponse<LoyaltyPointsResponse>> getLoyaltyPoints(
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        LoyaltyPointsResponse response = loyaltyService.getUserLoyaltyPoints(userId);
        return ResponseEntity.ok(GlobalApiResponse.success(response));
    }

    /**
     * Gets the transaction history for loyalty points.
     * 
     * @param jwt JWT token from authentication
     * @param pageable Pagination parameters
     * @return Paginated transaction history
     */
    @GetMapping("/transactions")
    @Operation(
            summary = "Get transaction history",
            description = "Retrieves paginated transaction history for loyalty points (earnings and redemptions)."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Transaction history retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = GlobalApiResponse.class)))
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<GlobalApiResponse<Page<LoyaltyTransactionResponse>>> getTransactionHistory(
            @AuthenticationPrincipal Jwt jwt,
            Pageable pageable) {
        UUID userId = UUID.fromString(jwt.getSubject());
        Page<LoyaltyTransactionResponse> transactions = loyaltyService.getTransactionHistory(userId, pageable);
        return ResponseEntity.ok(GlobalApiResponse.success(transactions));
    }

    /**
     * Generates or retrieves the referral code for the authenticated user.
     * 
     * @param jwt JWT token from authentication
     * @return Referral code
     */
    @GetMapping("/referral-code")
    @Operation(
            summary = "Get referral code",
            description = "Generates or retrieves the referral code for the authenticated user. " +
                    "The referral code can be shared with others to earn loyalty points."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Referral code retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = GlobalApiResponse.class)))
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<GlobalApiResponse<String>> getReferralCode(@AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        String referralCode = loyaltyService.generateReferralCode(userId);
        return ResponseEntity.ok(GlobalApiResponse.success(referralCode));
    }
}

