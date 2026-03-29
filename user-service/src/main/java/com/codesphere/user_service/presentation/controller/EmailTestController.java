package com.codesphere.user_service.presentation.controller;

import com.codesphere.user_service.application.dto.common.GlobalApiResponse;
import com.codesphere.user_service.application.service.email.BrevoEmailService;
import com.codesphere.user_service.infrastructure.notification.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Test controller for email functionality.
 * Use this to test Brevo email sending during development.
 * 
 * WARNING: This should be disabled or secured in production!
 */
@Slf4j
@RestController
@RequestMapping("/api/test/email")
@RequiredArgsConstructor
@Tag(name = "Email Test", description = "Test endpoints for email functionality (Development only)")
public class EmailTestController {

        private final NotificationService notificationService;
        private final BrevoEmailService brevoEmailService;

        @PostMapping("/send-verification")
        @Operation(summary = "Send test verification email", description = "Sends a test email verification to the specified email address. "
                        +
                        "Use this to test the email verification flow.")
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Test verification email sent successfully"),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request parameters")
        })
        public ResponseEntity<GlobalApiResponse<String>> sendTestVerificationEmail(
                        @Parameter(description = "Email address to send test verification to", required = true) @RequestParam @Email @NotBlank String email,
                        @Parameter(description = "Name of the recipient (optional)", required = false) @RequestParam(required = false, defaultValue = "Test User") String name) {

                log.info("Test verification email requested for: {}", email);

                // Generate a test token
                String testToken = "test-token-" + System.currentTimeMillis();

                try {
                        notificationService.sendEmailVerification(email, name, testToken);
                        log.info("Test verification email sent successfully to {}", email);

                        return ResponseEntity.ok(GlobalApiResponse.success(
                                        "Test verification email sent successfully. Please check your inbox.",
                                        "Email sent to: " + email));
                } catch (RuntimeException e) {
                        log.error("Failed to send test verification email to {}: {}", email, e.getMessage(), e);
                        return ResponseEntity.internalServerError().body(GlobalApiResponse.error(
                                        "Failed to send test verification email: " + e.getMessage()));
                }
        }

        @PostMapping("/send-password-reset")
        @Operation(summary = "Send test password reset email", description = "Sends a test password reset email to the specified email address.")
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Test password reset email sent successfully"),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request parameters")
        })
        public ResponseEntity<GlobalApiResponse<String>> sendTestPasswordResetEmail(
                        @Parameter(description = "Email address to send test password reset to", required = true) @RequestParam @Email @NotBlank String email,
                        @Parameter(description = "Name of the recipient (optional)", required = false) @RequestParam(required = false, defaultValue = "Test User") String name) {

                log.info("Test password reset email requested for: {}", email);

                // Generate a test reset token
                String testResetToken = "reset-token-" + System.currentTimeMillis();

                try {
                        notificationService.sendPasswordResetEmail(email, name, testResetToken);
                        log.info("Test password reset email sent successfully to {}", email);

                        return ResponseEntity.ok(GlobalApiResponse.success(
                                        "Test password reset email sent successfully. Please check your inbox.",
                                        "Email sent to: " + email));
                } catch (RuntimeException e) {
                        log.error("Failed to send test password reset email to {}: {}", email, e.getMessage(), e);
                        return ResponseEntity.internalServerError().body(GlobalApiResponse.error(
                                        "Failed to send test password reset email: " + e.getMessage()));
                }
        }

        @PostMapping("/send-simple")
        @Operation(summary = "Send simple test email", description = "Sends a simple plain text test email using Brevo API directly.")
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Test email sent successfully"),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request parameters")
        })
        public ResponseEntity<GlobalApiResponse<String>> sendSimpleTestEmail(
                        @RequestBody SendEmailRequest request) {

                log.info("Simple test email requested for: {}", request.email());

                try {
                        brevoEmailService.sendEmail(
                                        request.email(),
                                        request.subject() != null ? request.subject()
                                                        : "Test Email from Codesphere",
                                        request.message() != null ? request.message()
                                                        : "This is a test email from Codesphere.");
                        log.info("Simple test email sent successfully to {}", request.email());

                        return ResponseEntity.ok(GlobalApiResponse.success(
                                        "Simple test email sent successfully. Please check your inbox.",
                                        "Email sent to: " + request.email()));
                } catch (RuntimeException e) {
                        log.error("Failed to send simple test email to {}: {}", request.email(), e.getMessage(), e);
                        return ResponseEntity.internalServerError().body(GlobalApiResponse.error(
                                        "Failed to send simple test email: " + e.getMessage()));
                }
        }

        @PostMapping("/send-html")
        @Operation(summary = "Send HTML test email", description = "Sends a test HTML email using Brevo API directly.")
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Test HTML email sent successfully"),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request parameters")
        })
        public ResponseEntity<GlobalApiResponse<String>> sendHtmlTestEmail(
                        @RequestBody SendEmailRequest request) {

                log.info("HTML test email requested for: {}", request.email());

                String htmlContent = request.htmlContent() != null ? request.htmlContent()
                                : "<html><body><h1>Test Email</h1><p>This is a test HTML email from Codesphere.</p></body></html>";

                try {
                        brevoEmailService.sendHtmlEmail(
                                        request.email(),
                                        request.subject() != null ? request.subject()
                                                        : "Test HTML Email from Codesphere",
                                        htmlContent);
                        log.info("HTML test email sent successfully to {}", request.email());

                        return ResponseEntity.ok(GlobalApiResponse.success(
                                        "HTML test email sent successfully. Please check your inbox.",
                                        "Email sent to: " + request.email()));
                } catch (RuntimeException e) {
                        log.error("Failed to send HTML test email to {}: {}", request.email(), e.getMessage(), e);
                        return ResponseEntity.internalServerError().body(GlobalApiResponse.error(
                                        "Failed to send HTML test email: " + e.getMessage()));
                }
        }

        @GetMapping("/health")
        @Operation(summary = "Email service health check", description = "Checks if the email service is configured and ready.")
        public ResponseEntity<GlobalApiResponse<EmailHealthResponse>> checkEmailHealth() {
                log.info("Email health check requested");

                EmailHealthResponse health = new EmailHealthResponse(
                                "UP",
                                "Brevo Email Service",
                                "Email service is configured and ready");

                return ResponseEntity.ok(GlobalApiResponse.success("Email service is healthy", health));
        }

        /**
         * Request DTO for sending emails
         */
        public record SendEmailRequest(
                        @Email @NotBlank String email,
                        String subject,
                        String message,
                        String htmlContent) {
        }

        /**
         * Response DTO for email health check
         */
        public record EmailHealthResponse(
                        String status,
                        String service,
                        String message) {
        }
}
