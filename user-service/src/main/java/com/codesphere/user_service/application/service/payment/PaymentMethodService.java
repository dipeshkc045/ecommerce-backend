package com.codesphere.user_service.application.service.payment;

import com.codesphere.user_service.application.dto.request.payment.PaymentMethodRequest;
import com.codesphere.user_service.application.dto.response.payment.PaymentMethodResponse;
import java.util.List;
import java.util.UUID;

public interface PaymentMethodService {
    PaymentMethodResponse addPaymentMethod(UUID userId, String userType, PaymentMethodRequest request);
    PaymentMethodResponse updatePaymentMethod(UUID userId, String userType, UUID paymentMethodId, PaymentMethodRequest request);
    void deletePaymentMethod(UUID userId, String userType, UUID paymentMethodId);
    List<PaymentMethodResponse> getUserPaymentMethods(UUID userId, String userType);
    PaymentMethodResponse getPaymentMethodById(UUID userId, String userType, UUID paymentMethodId);
    PaymentMethodResponse setDefaultPaymentMethod(UUID userId, String userType, UUID paymentMethodId);
    void checkExpiringCards();
}

