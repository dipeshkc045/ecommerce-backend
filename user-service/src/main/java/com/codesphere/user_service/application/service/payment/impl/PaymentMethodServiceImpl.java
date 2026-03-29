package com.codesphere.user_service.application.service.payment.impl;

import com.codesphere.user_service.domain.common.UserType;
import com.codesphere.user_service.application.dto.request.payment.PaymentMethodRequest;
import com.codesphere.user_service.application.dto.response.payment.PaymentMethodResponse;
import com.codesphere.user_service.domain.payment.entity.PaymentMethod;
import com.codesphere.user_service.shared.exception.ResourceNotFoundException;
import com.codesphere.user_service.domain.payment.repository.PaymentMethodRepository;
import com.codesphere.user_service.infrastructure.mybatis.mapper.PaymentMethodReadMapper;
import com.codesphere.user_service.application.service.payment.PaymentMethodService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentMethodServiceImpl implements PaymentMethodService {
    private final PaymentMethodRepository paymentMethodRepository;
    private final PaymentMethodReadMapper paymentMethodReadMapper;

    @Override
    @Transactional
    public PaymentMethodResponse addPaymentMethod(UUID userId, String userType, PaymentMethodRequest request) {
        // If this is set as default, unset other defaults
        if (Boolean.TRUE.equals(request.getIsDefault())) {
            unsetDefaultPaymentMethods(userId, UserType.valueOf(userType));
        }

        PaymentMethod paymentMethod = new PaymentMethod();
        paymentMethod.setUserId(userId);
        paymentMethod.setUserType(PaymentMethod.UserType.valueOf(userType));
        paymentMethod.setType(request.getType());
        paymentMethod.setToken(request.getToken());
        paymentMethod.setLast4Digits(request.getLast4Digits());
        paymentMethod.setCardHolderName(request.getCardHolderName());
        paymentMethod.setBrand(request.getBrand());
        paymentMethod.setExpiryDate(request.getExpiryDate());
        paymentMethod.setBillingAddressId(request.getBillingAddressId());
        paymentMethod.setIsDefault(request.getIsDefault() != null ? request.getIsDefault() : false);
        paymentMethod.setIsActive(true);

        paymentMethod = paymentMethodRepository.save(paymentMethod);
        return mapToResponse(paymentMethod);
    }

    @Override
    @Transactional
    public PaymentMethodResponse updatePaymentMethod(UUID userId, String userType, UUID paymentMethodId, PaymentMethodRequest request) {
        PaymentMethod paymentMethod = getPaymentMethod(paymentMethodId);

        if (!paymentMethod.getUserId().equals(userId) || !paymentMethod.getUserType().name().equals(userType)) {
            throw new ResourceNotFoundException("PaymentMethod", paymentMethodId.toString());
        }

        // If setting as default, unset other defaults
        if (Boolean.TRUE.equals(request.getIsDefault()) && !paymentMethod.getIsDefault()) {
            unsetDefaultPaymentMethods(userId, UserType.valueOf(userType));
        }

        if (request.getType() != null) paymentMethod.setType(request.getType());
        if (request.getToken() != null) paymentMethod.setToken(request.getToken());
        if (request.getLast4Digits() != null) paymentMethod.setLast4Digits(request.getLast4Digits());
        if (request.getCardHolderName() != null) paymentMethod.setCardHolderName(request.getCardHolderName());
        if (request.getBrand() != null) paymentMethod.setBrand(request.getBrand());
        if (request.getExpiryDate() != null) paymentMethod.setExpiryDate(request.getExpiryDate());
        if (request.getBillingAddressId() != null) paymentMethod.setBillingAddressId(request.getBillingAddressId());
        if (request.getIsDefault() != null) paymentMethod.setIsDefault(request.getIsDefault());

        paymentMethod = paymentMethodRepository.save(paymentMethod);
        return mapToResponse(paymentMethod);
    }

    @Override
    @Transactional
    public void deletePaymentMethod(UUID userId, String userType, UUID paymentMethodId) {
        PaymentMethod paymentMethod = getPaymentMethod(paymentMethodId);

        if (!paymentMethod.getUserId().equals(userId) || !paymentMethod.getUserType().name().equals(userType)) {
            throw new ResourceNotFoundException("PaymentMethod", paymentMethodId.toString());
        }

        paymentMethod.setIsActive(false);
        paymentMethodRepository.save(paymentMethod);
    }

    @Override
    public List<PaymentMethodResponse> getUserPaymentMethods(UUID userId, String userType) {
        List<PaymentMethod> paymentMethods = paymentMethodReadMapper.findActiveByUser(
                userId, PaymentMethod.UserType.valueOf(userType));
        return paymentMethods.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public PaymentMethodResponse getPaymentMethodById(UUID userId, String userType, UUID paymentMethodId) {
        PaymentMethod paymentMethod = getPaymentMethod(paymentMethodId);

        if (!paymentMethod.getUserId().equals(userId) || !paymentMethod.getUserType().name().equals(userType)) {
            throw new ResourceNotFoundException("PaymentMethod", paymentMethodId.toString());
        }

        return mapToResponse(paymentMethod);
    }

    @Override
    @Transactional
    public PaymentMethodResponse setDefaultPaymentMethod(UUID userId, String userType, UUID paymentMethodId) {
        PaymentMethod paymentMethod = getPaymentMethod(paymentMethodId);

        if (!paymentMethod.getUserId().equals(userId) || !paymentMethod.getUserType().name().equals(userType)) {
            throw new ResourceNotFoundException("PaymentMethod", paymentMethodId.toString());
        }

        unsetDefaultPaymentMethods(userId, UserType.valueOf(userType));
        paymentMethod.setIsDefault(true);
        paymentMethod = paymentMethodRepository.save(paymentMethod);
        return mapToResponse(paymentMethod);
    }

    @Override
    @Scheduled(cron = "0 0 2 * * ?") // Run daily at 2 AM
    public void checkExpiringCards() {
        LocalDate nextMonth = LocalDate.now().plusMonths(1);
        YearMonth nextMonthYear = YearMonth.from(nextMonth);
        
        List<PaymentMethod> expiringCards = paymentMethodReadMapper.findActiveByExpiryDate(nextMonthYear.atDay(1));
        
        for (PaymentMethod card : expiringCards) {
            log.info("Card {} for user {} is expiring next month", card.getLast4Digits(), card.getUserId());
            // Here we would typically send a notification to the user
        }
    }

    private void unsetDefaultPaymentMethods(UUID userId, UserType userType) {
        PaymentMethod defaultPaymentMethod = paymentMethodReadMapper.findDefaultByUser(
                userId, PaymentMethod.UserType.valueOf(userType.name()));
        if (defaultPaymentMethod != null) {
            defaultPaymentMethod.setIsDefault(false);
            paymentMethodRepository.save(defaultPaymentMethod);
        }
    }

    private PaymentMethod getPaymentMethod(UUID paymentMethodId) {
        PaymentMethod paymentMethod = paymentMethodReadMapper.findById(paymentMethodId);
        if (paymentMethod == null) {
            throw new ResourceNotFoundException("PaymentMethod", paymentMethodId.toString());
        }
        return paymentMethod;
    }

    private PaymentMethodResponse mapToResponse(PaymentMethod paymentMethod) {
        return PaymentMethodResponse.builder()
                .id(paymentMethod.getId())
                .type(paymentMethod.getType())
                .token(paymentMethod.getToken())
                .last4Digits(paymentMethod.getLast4Digits())
                .cardHolderName(paymentMethod.getCardHolderName())
                .brand(paymentMethod.getBrand())
                .expiryDate(paymentMethod.getExpiryDate())
                .billingAddressId(paymentMethod.getBillingAddressId())
                .isDefault(paymentMethod.getIsDefault())
                .isActive(paymentMethod.getIsActive())
                .createdAt(paymentMethod.getCreatedAt())
                .updatedAt(paymentMethod.getUpdatedAt())
                .build();
    }
}