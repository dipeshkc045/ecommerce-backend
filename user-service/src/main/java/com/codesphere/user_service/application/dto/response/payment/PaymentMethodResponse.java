package com.codesphere.user_service.application.dto.response.payment;

import com.codesphere.user_service.domain.payment.entity.PaymentMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentMethodResponse {
    private UUID id;
    private PaymentMethod.PaymentType type;
    private String token;
    private String last4Digits;
    private String cardHolderName;
    private String brand;
    private LocalDate expiryDate;
    private String billingAddressId;
    private Boolean isDefault;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}