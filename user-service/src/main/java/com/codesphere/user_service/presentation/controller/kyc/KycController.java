package com.codesphere.user_service.presentation.controller.kyc;

import com.codesphere.user_service.application.dto.common.GlobalApiResponse;
import com.codesphere.user_service.application.service.kyc.KycService;
import com.codesphere.user_service.shared.exception.UnauthorizedException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

/**
 * REST controller for KYC (Know Your Customer) operations.
 * Handles document upload and verification for merchants.
 */
@Slf4j
@RestController
@RequestMapping("/api/kyc")
@RequiredArgsConstructor
@Tag(name = "KYC", description = "KYC verification APIs for merchants")
public class KycController {

        private final KycService kycService;

        @PostMapping("/upload-document")
        @Operation(summary = "Upload KYC document", description = "Uploads a KYC document for merchant verification. " +
                        "Supported document types: BUSINESS_LICENSE, TAX_CERTIFICATE, ID_PROOF, BANK_STATEMENT")
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Document uploaded successfully"),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - user not authenticated"),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid file or document type")
        })
        public ResponseEntity<GlobalApiResponse<String>> uploadDocument(
                        @RequestParam("document") MultipartFile file,
                        @RequestParam("documentType") String documentType) {

                UUID merchantId = getAuthenticatedUserId();

                // Note: File storage - in production, upload to cloud storage (S3, Azure Blob, etc.)
                // For now, we'll use a placeholder path
                String documentPath = "/uploads/kyc/" + merchantId + "/" + file.getOriginalFilename();

                kycService.uploadKycDocument(merchantId, documentPath, documentType);

                return ResponseEntity.ok(GlobalApiResponse.success(
                                "Document uploaded successfully",
                                "Document uploaded"));
        }

        @PostMapping("/submit-for-review")
        @Operation(summary = "Submit KYC for review", description = "Submits uploaded KYC documents for admin review. "
                        +
                        "Changes status from PENDING to UNDER_REVIEW.")
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "KYC submitted for review successfully"),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "No documents uploaded or already under review")
        })
        public ResponseEntity<GlobalApiResponse<String>> submitForReview() {
                UUID merchantId = getAuthenticatedUserId();
                kycService.submitKycForReview(merchantId);

                return ResponseEntity.ok(GlobalApiResponse.success(
                                "KYC documents submitted for review. You will be notified once the review is complete.",
                                "Submitted for review"));
        }

        @GetMapping("/status")
        @Operation(summary = "Get KYC status", description = "Returns the current KYC verification status for the authenticated merchant.")
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "KYC status retrieved successfully")
        })
        public ResponseEntity<GlobalApiResponse<String>> getStatus() {
                UUID merchantId = getAuthenticatedUserId();
                String status = kycService.getKycStatus(merchantId);

                return ResponseEntity.ok(GlobalApiResponse.success(
                                "KYC status retrieved",
                                status));
        }

        /**
         * Extract authenticated user ID from security context.
         * In a real implementation, this would extract from JWT token.
         */
        private UUID getAuthenticatedUserId() {
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                if (authentication == null || !authentication.isAuthenticated()) {
                        throw new UnauthorizedException("User not authenticated");
                }

                // Note: File storage - in production, extract user ID from JWT token claims
                // For now, this is a placeholder - you'll need to implement JWT parsing
                String principal = authentication.getName();
                try {
                        return UUID.fromString(principal);
                } catch (IllegalArgumentException e) {
                        throw new UnauthorizedException("Invalid user ID in authentication token");
                }
        }
}
