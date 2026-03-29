package com.codesphere.user_service.infrastructure.notification;

/**
 * Service interface for sending notifications (email, SMS).
 * This is a placeholder that can be integrated with actual email/SMS providers
 * like SendGrid, AWS SES, Twilio, etc.
 */
public interface NotificationService {
    
    /**
     * Send an email verification email to the user.
     * @param email Recipient email address
     * @param name User's name
     * @param verificationToken Token to verify the email
     */
    void sendEmailVerification(String email, String name, String verificationToken);
    
    /**
     * Send a phone verification OTP via SMS.
     * @param phone Phone number in E.164 format
     * @param otp OTP code to send
     */
    void sendPhoneVerificationOtp(String phone, String otp);
    
    /**
     * Send a password reset email.
     * @param email Recipient email address
     * @param name User's name
     * @param resetToken Token to reset the password
     */
    void sendPasswordResetEmail(String email, String name, String resetToken);
}

