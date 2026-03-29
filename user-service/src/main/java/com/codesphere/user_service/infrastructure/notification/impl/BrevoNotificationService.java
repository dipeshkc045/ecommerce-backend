package com.codesphere.user_service.infrastructure.notification.impl;

import com.codesphere.user_service.application.service.email.BrevoEmailService;
import com.codesphere.user_service.infrastructure.notification.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Brevo-based notification service implementation.
 * Uses Brevo API to send transactional emails for verification and password reset.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@org.springframework.context.annotation.Primary
public class BrevoNotificationService implements NotificationService {
    
    @Value("${app.base-url:http://localhost:8081}")
    private String baseUrl;

    private final BrevoEmailService brevoEmailService;

    @Override
    public void sendEmailVerification(String email, String name, String verificationToken) {
        String verificationLink = baseUrl + "/api/verification/verify-email?token=" + verificationToken;

        String subject = "Verify Your Email Address";

        // HTML email content
        String htmlContent = buildEmailVerificationHtml(name, verificationLink);
        
        // Plain text fallback
        String textContent = buildEmailVerificationText(name, verificationLink);

        try {
            brevoEmailService.sendEmailWithFallback(email, subject, htmlContent, textContent);
            log.info("Email verification sent successfully to {}", email);
        } catch (RuntimeException e) {
            log.error("Failed to send email verification to {}: {}", email, e.getMessage());
            throw new RuntimeException("Failed to send verification email", e);
        }
    }
    
    @Override
    public void sendPhoneVerificationOtp(String phone, String otp) {
        log.info("=== SMS VERIFICATION OTP ===");
        log.info("To: {}", phone);
        log.info("Message: Your verification code is: {}. This code will expire in 10 minutes.", otp);
        log.info("===========================");
        
        // SMS integration pending - requires SMS service setup (e.g., Twilio, AWS SNS, Brevo SMS)
        // For now, logging the OTP for development/testing purposes
    }
    
    @Override
    public void sendPasswordResetEmail(String email, String name, String resetToken) {
        String resetLink = baseUrl + "/api/password/reset?token=" + resetToken;
        
        String subject = "Reset Your Password";

        // HTML email content
        String htmlContent = buildPasswordResetHtml(name, resetLink);
        
        // Plain text fallback
        String textContent = buildPasswordResetText(name, resetLink);

        try {
            brevoEmailService.sendEmailWithFallback(email, subject, htmlContent, textContent);
            log.info("Password reset email sent successfully to {}", email);
        } catch (RuntimeException e) {
            log.error("Failed to send password reset email to {}: {}", email, e.getMessage());
            throw new RuntimeException("Failed to send password reset email", e);
        }
    }

    private String buildEmailVerificationHtml(String name, String verificationLink) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Verify Your Email</title>
            </head>
            <body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333; max-width: 600px; margin: 0 auto; padding: 20px;">
                <div style="background-color: #f4f4f4; padding: 20px; border-radius: 5px;">
                    <h2 style="color: #2c3e50;">Verify Your Email Address</h2>
                    <p>Hello %s,</p>
                    <p>Thank you for registering with Codesphere! Please verify your email address by clicking the button below:</p>
                    <div style="text-align: center; margin: 30px 0;">
                        <a href="%s" style="background-color: #3498db; color: white; padding: 12px 30px; text-decoration: none; border-radius: 5px; display: inline-block;">Verify Email</a>
                    </div>
                    <p>Or copy and paste this link into your browser:</p>
                    <p style="word-break: break-all; color: #3498db;">%s</p>
                    <p><strong>This link will expire in 24 hours.</strong></p>
                    <p>If you didn't create an account, please ignore this email.</p>
                    <hr style="border: none; border-top: 1px solid #eee; margin: 20px 0;">
                    <p style="color: #7f8c8d; font-size: 12px;">Regards,<br>Codesphere Team</p>
                </div>
            </body>
            </html>
            """.formatted(name, verificationLink, verificationLink);
    }

    private String buildEmailVerificationText(String name, String verificationLink) {
        return """
            Hello %s,
            
            Thank you for registering with Codesphere! Please verify your email address by clicking the link below:
            
            %s
            
            This link will expire in 24 hours.
            If you didn't create an account, please ignore this email.
            
            Regards,
            Codesphere Team
            """.formatted(name, verificationLink);
    }

    private String buildPasswordResetHtml(String name, String resetLink) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Reset Your Password</title>
            </head>
            <body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333; max-width: 600px; margin: 0 auto; padding: 20px;">
                <div style="background-color: #f4f4f4; padding: 20px; border-radius: 5px;">
                    <h2 style="color: #2c3e50;">Reset Your Password</h2>
                    <p>Hello %s,</p>
                    <p>You requested to reset your password. Click the button below to reset it:</p>
                    <div style="text-align: center; margin: 30px 0;">
                        <a href="%s" style="background-color: #e74c3c; color: white; padding: 12px 30px; text-decoration: none; border-radius: 5px; display: inline-block;">Reset Password</a>
                    </div>
                    <p>Or copy and paste this link into your browser:</p>
                    <p style="word-break: break-all; color: #3498db;">%s</p>
                    <p><strong>This link will expire in 1 hour.</strong></p>
                    <p>If you didn't request this, please ignore this email.</p>
                    <hr style="border: none; border-top: 1px solid #eee; margin: 20px 0;">
                    <p style="color: #7f8c8d; font-size: 12px;">Regards,<br>Codesphere Team</p>
                </div>
            </body>
            </html>
            """.formatted(name, resetLink, resetLink);
    }

    private String buildPasswordResetText(String name, String resetLink) {
        return """
            Hello %s,
            
            You requested to reset your password. Click the link below to reset it:
            
            %s
            
            This link will expire in 1 hour.
            If you didn't request this, please ignore this email.
            
            Regards,
            Codesphere Team
            """.formatted(name, resetLink);
    }
}

