package com.codesphere.user_service.presentation.controller.payment;

import com.codesphere.user_service.application.dto.common.GlobalApiResponse;
import com.codesphere.user_service.shared.constant.MessageKeys;
import com.codesphere.user_service.application.dto.request.payment.PaymentMethodRequest;
import com.codesphere.user_service.application.dto.response.payment.PaymentMethodResponse;
import com.codesphere.user_service.application.service.payment.PaymentMethodService;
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
@RequestMapping("/api/payment-methods")
@RequiredArgsConstructor
@Tag(name = "Payment Methods", description = "Payment method management APIs")
public class PaymentMethodController {
    private final PaymentMethodService paymentMethodService;

    @PostMapping
    @Operation(summary = "Add payment method", description = "Adds a new payment method for the authenticated user")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Payment method added successfully", content = {
                    @Content(mediaType = "application/json", schema = @Schema(implementation = PaymentMethodResponse.class)) }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input data", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<PaymentMethodResponse>> addPaymentMethod(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody PaymentMethodRequest request) {
        UUID userId = UUID.fromString(jwt.getSubject());
        String userType = jwt.getClaimAsString("userType");
        PaymentMethodResponse response = paymentMethodService.addPaymentMethod(userId, userType, request);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.PAYMENT_METHOD_CREATED, response));
    }

    @PutMapping("/{paymentMethodId}")
    @Operation(summary = "Update payment method", description = "Updates an existing payment method for the authenticated user")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Payment method updated successfully", content = {
                    @Content(mediaType = "application/json", schema = @Schema(implementation = PaymentMethodResponse.class)) }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input data", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Payment method not found", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<PaymentMethodResponse>> updatePaymentMethod(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID paymentMethodId,
            @Valid @RequestBody PaymentMethodRequest request) {
        UUID userId = UUID.fromString(jwt.getSubject());
        String userType = jwt.getClaimAsString("userType");
        PaymentMethodResponse response = paymentMethodService.updatePaymentMethod(userId, userType, paymentMethodId, request);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.PAYMENT_METHOD_UPDATED, response));
    }

    @DeleteMapping("/{paymentMethodId}")
    @Operation(summary = "Delete payment method", description = "Deletes a payment method for the authenticated user")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Payment method deleted successfully", content = {
                    @Content(mediaType = "application/json") }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Payment method not found", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<Void>> deletePaymentMethod(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID paymentMethodId) {
        UUID userId = UUID.fromString(jwt.getSubject());
        String userType = jwt.getClaimAsString("userType");
        paymentMethodService.deletePaymentMethod(userId, userType, paymentMethodId);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.PAYMENT_METHOD_DELETED, null));
    }

    @GetMapping
    @Operation(summary = "Get user payment methods", description = "Retrieves all payment methods for the authenticated user")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Payment methods retrieved successfully", content = {
                    @Content(mediaType = "application/json", schema = @Schema(implementation = PaymentMethodResponse.class)) }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<List<PaymentMethodResponse>>> getUserPaymentMethods(@AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        String userType = jwt.getClaimAsString("userType");
        List<PaymentMethodResponse> response = paymentMethodService.getUserPaymentMethods(userId, userType);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.PAYMENT_METHOD_LIST_FETCHED, response));
    }

    @GetMapping("/{paymentMethodId}")
    @Operation(summary = "Get payment method by ID", description = "Retrieves a specific payment method for the authenticated user")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Payment method retrieved successfully", content = {
                    @Content(mediaType = "application/json", schema = @Schema(implementation = PaymentMethodResponse.class)) }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Payment method not found", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<PaymentMethodResponse>> getPaymentMethodById(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID paymentMethodId) {
        UUID userId = UUID.fromString(jwt.getSubject());
        String userType = jwt.getClaimAsString("userType");
        PaymentMethodResponse response = paymentMethodService.getPaymentMethodById(userId, userType, paymentMethodId);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.PAYMENT_METHOD_FETCHED, response));
    }

    @PutMapping("/{paymentMethodId}/default")
    @Operation(summary = "Set default payment method", description = "Sets a payment method as the default for the authenticated user")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Default payment method set successfully", content = {
                    @Content(mediaType = "application/json", schema = @Schema(implementation = PaymentMethodResponse.class)) }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Payment method not found", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<PaymentMethodResponse>> setDefaultPaymentMethod(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID paymentMethodId) {
        UUID userId = UUID.fromString(jwt.getSubject());
        String userType = jwt.getClaimAsString("userType");
        PaymentMethodResponse response = paymentMethodService.setDefaultPaymentMethod(userId, userType, paymentMethodId);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.PAYMENT_METHOD_SET_DEFAULT, response));
    }
}