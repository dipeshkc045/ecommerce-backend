package com.codesphere.user_service.application.dto.request.payment;

import com.codesphere.user_service.domain.payment.entity.PaymentMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class PaymentMethodRequest {
    @NotNull(message = "Payment type is required")
    private PaymentMethod.PaymentType type;

    @NotBlank(message = "Token is required")
    private String token;

    private String last4Digits;
    private String cardHolderName;
    private String brand;
    private LocalDate expiryDate;
    private String billingAddressId;
    private Boolean isDefault = false;
}