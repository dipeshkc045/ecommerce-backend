package com.codesphere.user_service.application.service.kyc.impl;

import com.codesphere.user_service.application.service.kyc.KycService;
import com.codesphere.user_service.domain.common.KycStatus;
import com.codesphere.user_service.domain.user.entity.Merchant;
import com.codesphere.user_service.domain.user.repository.MerchantRepository;
import com.codesphere.user_service.infrastructure.mybatis.mapper.MerchantReadMapper;
import com.codesphere.user_service.shared.exception.BadRequestException;
import com.codesphere.user_service.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * Implementation of KYC service for merchant verification.
 * Handles document upload and status management.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KycServiceImpl implements KycService {
    
    private final MerchantRepository merchantRepository;
    private final MerchantReadMapper merchantReadMapper;
    
    @Override
    @Transactional
    public void uploadKycDocument(UUID merchantId, String documentPath, String documentType) {
        Merchant merchant = getMerchant(merchantId);
        
        // Store document path (in production, this would be handled by a file storage service)
        merchant.setKycDocumentPath(documentPath);
        merchantRepository.save(merchant);
        
        log.info("KYC document uploaded for merchant {}: {}", merchantId, documentType);
    }
    
    @Override
    @Transactional
    public void submitKycForReview(UUID merchantId) {
        Merchant merchant = getMerchant(merchantId);
        
        if (merchant.getKycDocumentPath() == null || merchant.getKycDocumentPath().isEmpty()) {
            throw new BadRequestException("Please upload KYC documents before submitting for review");
        }
        
        if (merchant.getKycStatus() == KycStatus.VERIFIED) {
            throw new BadRequestException("KYC is already verified");
        }
        
        if (merchant.getKycStatus() == KycStatus.UNDER_REVIEW) {
            throw new BadRequestException("KYC is already under review");
        }
        
        merchant.setKycStatus(KycStatus.UNDER_REVIEW);
        merchantRepository.save(merchant);
        
        log.info("KYC submitted for review for merchant {}", merchantId);
        
        // Note: Notify admin team about new KYC submission (event publishing pending)
        // eventPublisherService.publishKycSubmittedEvent(merchantId);
    }
    
    @Override
    public String getKycStatus(UUID merchantId) {
        Merchant merchant = getMerchant(merchantId);
        return merchant.getKycStatus().name();
    }
    
    private Merchant getMerchant(UUID merchantId) {
        Optional<Merchant> merchant = Optional.ofNullable(merchantReadMapper.findById(merchantId));
        return merchant.orElseThrow(() -> new ResourceNotFoundException("Merchant", merchantId.toString()));
    }
}

