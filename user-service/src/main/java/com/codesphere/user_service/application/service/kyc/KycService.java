package com.codesphere.user_service.application.service.kyc;

import java.util.UUID;

/**
 * Service interface for KYC (Know Your Customer) verification operations.
 * Handles document upload and verification for merchants.
 */
public interface KycService {
    
    /**
     * Upload KYC documents for merchant verification.
     * @param merchantId Merchant ID
     * @param documentPath Path to the uploaded document
     * @param documentType Type of document (e.g., "BUSINESS_LICENSE", "TAX_CERTIFICATE", "ID_PROOF")
     */
    void uploadKycDocument(UUID merchantId, String documentPath, String documentType);
    
    /**
     * Submit KYC documents for review.
     * Moves merchant KYC status from PENDING to UNDER_REVIEW.
     * @param merchantId Merchant ID
     */
    void submitKycForReview(UUID merchantId);
    
    /**
     * Get KYC status for a merchant.
     * @param merchantId Merchant ID
     * @return Current KYC status
     */
    String getKycStatus(UUID merchantId);
}

