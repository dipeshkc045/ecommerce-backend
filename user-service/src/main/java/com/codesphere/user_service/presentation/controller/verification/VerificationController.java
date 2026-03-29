package com.codesphere.user_service.presentation.controller.verification;

import com.codesphere.user_service.application.dto.common.GlobalApiResponse;
import com.codesphere.user_service.application.dto.request.verification.VerifyEmailRequest;
import com.codesphere.user_service.application.dto.request.verification.VerifyPhoneRequest;
import com.codesphere.user_service.application.dto.response.verification.VerificationResponse;
import com.codesphere.user_service.application.service.verification.VerificationService;
import com.codesphere.user_service.shared.exception.UnauthorizedException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for user verification operations.
 * Handles email and phone verification for both customers and merchants.
 */
@Slf4j
@RestController
@RequestMapping("/api/verification")
@RequiredArgsConstructor
@Tag(name = "Verification", description = "User verification APIs for email and phone verification")
public class VerificationController {

        private final VerificationService verificationService;

        @PostMapping("/send-email-verification")
        @Operation(summary = "Send email verification", description = "Sends an email verification token to the authenticated user's email address.")
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Verification email sent successfully"),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - user not authenticated")
        })
        public ResponseEntity<GlobalApiResponse<String>> sendEmailVerification(
                        @Parameter(description = "User type: CUSTOMER or MERCHANT", required = true) @RequestParam String userType) {

                UUID userId = getAuthenticatedUserId();
                verificationService.sendEmailVerification(userId, userType);

                return ResponseEntity.ok(GlobalApiResponse.success(
                                "Verification email sent successfully. Please check your email.",
                                "Email sent"));
        }

        @PostMapping("/verify-email")
        @Operation(summary = "Verify email address", description = "Verifies the user's email address using the verification token sent via email.")
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Email verified successfully"),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid or expired token")
        })
        public ResponseEntity<GlobalApiResponse<VerificationResponse>> verifyEmail(
                        @Valid @RequestBody VerifyEmailRequest request) {

                boolean verified = verificationService.verifyEmail(request.getToken());

                if (!verified) {
                        throw new UnauthorizedException("Email verification failed");
                }

                VerificationResponse response = VerificationResponse.builder()
                                .emailVerified(true)
                                .message("Email verified successfully")
                                .build();

                return ResponseEntity.ok(GlobalApiResponse.success("Email verified successfully", response));
        }

        @GetMapping("/verify-email")
        @Operation(summary = "Verify email address (GET)", description = "Verifies the user's email address using the verification token from URL parameter. "
                        +
                        "This endpoint is used when users click the verification link in their email.")
        public ResponseEntity<GlobalApiResponse<VerificationResponse>> verifyEmailGet(
                        @Parameter(description = "Email verification token", required = true) @RequestParam String token) {

                boolean verified = verificationService.verifyEmail(token);

                if (!verified) {
                        throw new UnauthorizedException("Email verification failed");
                }

                VerificationResponse response = VerificationResponse.builder()
                                .emailVerified(true)
                                .message("Email verified successfully")
                                .build();

                return ResponseEntity.ok(GlobalApiResponse.success("Email verified successfully", response));
        }

        @PostMapping("/send-phone-verification")
        @Operation(summary = "Send phone verification OTP", description = "Sends a 6-digit OTP to the authenticated user's phone number for verification.")
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "OTP sent successfully"),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - user not authenticated")
        })
        public ResponseEntity<GlobalApiResponse<String>> sendPhoneVerification(
                        @Parameter(description = "User type: CUSTOMER or MERCHANT", required = true) @RequestParam String userType) {

                UUID userId = getAuthenticatedUserId();
                verificationService.sendPhoneVerificationOtp(userId, userType);

                return ResponseEntity.ok(GlobalApiResponse.success(
                                "Verification OTP sent successfully. Please check your phone.",
                                "OTP sent"));
        }

        @PostMapping("/verify-phone")
        @Operation(summary = "Verify phone number", description = "Verifies the user's phone number using the OTP sent via SMS.")
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Phone verified successfully"),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid or expired OTP")
        })
        public ResponseEntity<GlobalApiResponse<VerificationResponse>> verifyPhone(
                        @Parameter(description = "User type: CUSTOMER or MERCHANT", required = true) @RequestParam String userType,
                        @Valid @RequestBody VerifyPhoneRequest request) {

                UUID userId = getAuthenticatedUserId();
                boolean verified = verificationService.verifyPhone(userId, userType, request.getOtp());

                if (!verified) {
                        throw new UnauthorizedException("Phone verification failed");
                }

                VerificationResponse response = VerificationResponse.builder()
                                .phoneVerified(true)
                                .message("Phone verified successfully")
                                .build();

                return ResponseEntity.ok(GlobalApiResponse.success("Phone verified successfully", response));
        }

        @PostMapping("/resend-email-verification")
        @Operation(summary = "Resend email verification", description = "Resends the email verification token to the authenticated user.")
        public ResponseEntity<GlobalApiResponse<String>> resendEmailVerification(
                        @Parameter(description = "User type: CUSTOMER or MERCHANT", required = true) @RequestParam String userType) {

                UUID userId = getAuthenticatedUserId();
                verificationService.resendEmailVerification(userId, userType);

                return ResponseEntity.ok(GlobalApiResponse.success(
                                "Verification email resent successfully. Please check your email.",
                                "Email resent"));
        }

        @PostMapping("/resend-phone-verification")
        @Operation(summary = "Resend phone verification OTP", description = "Resends the phone verification OTP to the authenticated user.")
        public ResponseEntity<GlobalApiResponse<String>> resendPhoneVerification(
                        @Parameter(description = "User type: CUSTOMER or MERCHANT", required = true) @RequestParam String userType) {

                UUID userId = getAuthenticatedUserId();
                verificationService.resendPhoneVerificationOtp(userId, userType);

                return ResponseEntity.ok(GlobalApiResponse.success(
                                "Verification OTP resent successfully. Please check your phone.",
                                "OTP resent"));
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

                // Note: Extract user ID from JWT token claims when security is fully integrated
                // For now, this is a placeholder - you'll need to implement JWT parsing
                String principal = authentication.getName();
                try {
                        return UUID.fromString(principal);
                } catch (IllegalArgumentException e) {
                        throw new UnauthorizedException("Invalid user ID in authentication token");
                }
        }
}
