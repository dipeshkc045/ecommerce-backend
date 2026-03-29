package com.codesphere.user_service.infrastructure.notification.impl;

import com.codesphere.user_service.application.service.email.EmailService;
import com.codesphere.user_service.infrastructure.notification.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;

/**
 * Logging-based notification service implementation.
 * In production, replace this with actual email/SMS service integration
 * (e.g., SendGrid, AWS SES, Twilio).
 */
@Slf4j
// @Service - Disabled in favor of BrevoNotificationService
@org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(
    name = "app.notification.use-logging",
    havingValue = "true",
    matchIfMissing = false
)
@RequiredArgsConstructor
public class LoggingNotificationService implements NotificationService {
    
    @Value("${app.base-url:http://localhost:8081}")
    private String baseUrl;

    private final EmailService emailService;
    @Override
    public void sendEmailVerification(String email, String name, String token) {

        String verificationLink = baseUrl + "/api/verification/verify-email?token=" + token;

        String subject = "Verify Your Email Address";

        String body =
                "Hello " + name + ",\n\n" +
                        "Please verify your email address by clicking the link below:\n\n" +
                        verificationLink + "\n\n" +
                        "This link will expire in 24 hours.\n" +
                        "If you didn't create an account, please ignore this email.\n\n" +
                        "Regards,\nCodesphere";

        emailService.sendEmail(email, subject, body);
    }
    
    @Override
    public void sendPhoneVerificationOtp(String phone, String otp) {
        log.info("=== SMS VERIFICATION OTP ===");
        log.info("To: {}", phone);
        log.info("Message: Your verification code is: {}. This code will expire in 10 minutes.", otp);
        log.info("===========================");
        
        // SMS integration pending - requires SMS service setup (e.g., Twilio, AWS SNS)
        // smsService.send(phone, "Your verification code is: " + otp);
    }
    
    @Override
    public void sendPasswordResetEmail(String email, String name, String resetToken) {
        String resetLink = baseUrl + "/api/password/reset?token=" + resetToken;
        
        log.info("=== PASSWORD RESET EMAIL ===");
        log.info("To: {}", email);
        log.info("Subject: Reset Your Password");
        log.info("Body:");
        log.info("Hello {},", name);
        log.info("");
        log.info("You requested to reset your password. Click the link below:");
        log.info("");
        log.info("Reset Link: {}", resetLink);
        log.info("");
        log.info("This link will expire in 1 hour.");
        log.info("If you didn't request this, please ignore this email.");
        log.info("===========================" );
        
        // Email integration pending - requires email service configuration
    }
}

