package com.codesphere.user_service.application.service.verification;

import com.codesphere.user_service.domain.user.entity.Customer;
import com.codesphere.user_service.domain.user.entity.Merchant;

import java.util.UUID;

/**
 * Service interface for user verification operations.
 * Handles email and phone verification for both customers and merchants.
 */
public interface VerificationService {
    
    /**
     * Send email verification token to the user.
     * This method fetches the user from the database.
     * Use the overloaded method with entity object during registration to avoid DB fetch issues.
     * 
     * @param userId User ID
     * @param userType CUSTOMER or MERCHANT
     */
    void sendEmailVerification(UUID userId, String userType);
    
    /**
     * Send email verification token to the customer.
     * Use this method during registration when the customer object is already available.
     * 
     * @param customer Customer entity object
     */
    void sendEmailVerification(Customer customer);
    
    /**
     * Send email verification token to the merchant.
     * Use this method during registration when the merchant object is already available.
     * 
     * @param merchant Merchant entity object
     */
    void sendEmailVerification(Merchant merchant);
    
    /**
     * Verify email using the verification token.
     * @param token Email verification token
     * @return true if verification successful
     */
    boolean verifyEmail(String token);
    
    /**
     * Send phone verification OTP to the user.
     * This method fetches the user from the database.
     * Use the overloaded method with entity object during registration to avoid DB fetch issues.
     * 
     * @param userId User ID
     * @param userType CUSTOMER or MERCHANT
     */
    void sendPhoneVerificationOtp(UUID userId, String userType);
    
    /**
     * Send phone verification OTP to the customer.
     * Use this method during registration when the customer object is already available.
     * 
     * @param customer Customer entity object
     */
    void sendPhoneVerificationOtp(Customer customer);
    
    /**
     * Send phone verification OTP to the merchant.
     * Use this method during registration when the merchant object is already available.
     * 
     * @param merchant Merchant entity object
     */
    void sendPhoneVerificationOtp(Merchant merchant);
    
    /**
     * Verify phone number using OTP.
     * @param userId User ID
     * @param userType CUSTOMER or MERCHANT
     * @param otp OTP code
     * @return true if verification successful
     */
    boolean verifyPhone(UUID userId, String userType, String otp);
    
    /**
     * Resend email verification token.
     * @param userId User ID
     * @param userType CUSTOMER or MERCHANT
     */
    void resendEmailVerification(UUID userId, String userType);
    
    /**
     * Resend phone verification OTP.
     * @param userId User ID
     * @param userType CUSTOMER or MERCHANT
     */
    void resendPhoneVerificationOtp(UUID userId, String userType);
}

