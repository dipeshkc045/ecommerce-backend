package com.codesphere.user_service.application.service.gdpr.impl;

import com.codesphere.user_service.domain.common.UserType;
import com.codesphere.user_service.domain.wishlist.entity.Wishlist;
import com.codesphere.user_service.domain.wishlist.entity.WishlistItem;
import com.codesphere.user_service.domain.wishlist.repository.WishlistItemRepository;
import com.codesphere.user_service.domain.address.entity.Address;
import com.codesphere.user_service.domain.payment.entity.PaymentMethod;
import com.codesphere.user_service.domain.security.entity.LoginHistory;
import com.codesphere.user_service.domain.security.entity.SecuritySession;
import com.codesphere.user_service.domain.user.entity.Customer;
import com.codesphere.user_service.domain.user.entity.Merchant;
import com.codesphere.user_service.domain.loyalty.entity.LoyaltyPoints;
import com.codesphere.user_service.domain.preferences.entity.UserPreferences;
import com.codesphere.user_service.application.service.gdpr.GdprService;
import com.codesphere.user_service.infrastructure.mybatis.mapper.AddressReadMapper;
import com.codesphere.user_service.infrastructure.mybatis.mapper.CustomerReadMapper;
import com.codesphere.user_service.infrastructure.mybatis.mapper.LoyaltyPointsReadMapper;
import com.codesphere.user_service.infrastructure.mybatis.mapper.LoginHistoryReadMapper;
import com.codesphere.user_service.infrastructure.mybatis.mapper.MerchantReadMapper;
import com.codesphere.user_service.infrastructure.mybatis.mapper.PaymentMethodReadMapper;
import com.codesphere.user_service.infrastructure.mybatis.mapper.SecuritySessionReadMapper;
import com.codesphere.user_service.infrastructure.mybatis.mapper.UserPreferencesReadMapper;
import com.codesphere.user_service.infrastructure.mybatis.mapper.WishlistItemReadMapper;
import com.codesphere.user_service.infrastructure.mybatis.mapper.WishlistReadMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Slf4j
@Service
@RequiredArgsConstructor
public class GdprServiceImpl implements GdprService {
    private final WishlistItemRepository wishlistItemRepository;
    private final CustomerReadMapper customerReadMapper;
    private final MerchantReadMapper merchantReadMapper;
    private final AddressReadMapper addressReadMapper;
    private final PaymentMethodReadMapper paymentMethodReadMapper;
    private final LoginHistoryReadMapper loginHistoryReadMapper;
    private final SecuritySessionReadMapper securitySessionReadMapper;
    private final WishlistReadMapper wishlistReadMapper;
    private final WishlistItemReadMapper wishlistItemReadMapper;
    private final LoyaltyPointsReadMapper loyaltyPointsReadMapper;
    private final UserPreferencesReadMapper userPreferencesReadMapper;

    @Override
    @Transactional(readOnly = true)
    public byte[] exportUserData(UUID userId, String userType) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ZipOutputStream zos = new ZipOutputStream(baos);
             PrintWriter writer = new PrintWriter(zos)) {

            // Export profile data
            zos.putNextEntry(new ZipEntry("profile.json"));
            exportProfileData(writer, userId, userType);
            zos.closeEntry();

            // Export address data
            zos.putNextEntry(new ZipEntry("addresses.json"));
            exportAddressData(writer, userId, userType);
            zos.closeEntry();

            // Export payment methods
            zos.putNextEntry(new ZipEntry("payment_methods.json"));
            exportPaymentMethodData(writer, userId, userType);
            zos.closeEntry();

            // Export login history
            zos.putNextEntry(new ZipEntry("login_history.json"));
            exportLoginHistoryData(writer, userId, userType);
            zos.closeEntry();

            // Export security sessions
            zos.putNextEntry(new ZipEntry("security_sessions.json"));
            exportSecuritySessionData(writer, userId, userType);
            zos.closeEntry();

            // Export wishlist data
            zos.putNextEntry(new ZipEntry("wishlists.json"));
            exportWishlistData(writer, userId);
            zos.closeEntry();

            // Export loyalty data
            zos.putNextEntry(new ZipEntry("loyalty_points.json"));
            exportLoyaltyData(writer, userId);
            zos.closeEntry();

            // Export preferences
            zos.putNextEntry(new ZipEntry("preferences.json"));
            exportPreferencesData(writer, userId);
            zos.closeEntry();

            zos.finish();
            return baos.toByteArray();
        } catch (IOException e) {
            log.error("Error exporting user data for user {}: {}", userId, e.getMessage(), e);
            throw new RuntimeException("Failed to export user data", e);
        }
    }

    @Override
    @Transactional
    public void deleteUserData(UUID userId, String userType) {
        try {
            // Delete all related data
            // Note: In a real implementation, you would need to add deleteByUserId methods to the repositories
            // For now, we'll log what would be deleted
            log.info("Would delete user preferences for user {}", userId);
            log.info("Would delete loyalty transactions for user {}", userId);
            log.info("Would delete loyalty points for user {}", userId);
            
            // Delete wishlist items and wishlists
            for (Wishlist wishlist : wishlistReadMapper.findByUserId(userId)) {
                wishlistItemRepository.deleteByWishlistId(wishlist.getId());
            }
            log.info("Would delete wishlists for user {}", userId);
            
            log.info("Would delete security sessions for user {}", userId);
            log.info("Would delete login history for user {}", userId);
            
            log.info("Would delete payment methods for user {} of type {}", userId, userType);
            log.info("Would delete addresses for user {} of type {}", userId, userType);
            
            // Delete the user profile
            if (UserType.CUSTOMER.name().equals(userType)) {
                log.info("Would delete customer profile for user {}", userId);
            } else if (UserType.MERCHANT.name().equals(userType)) {
                log.info("Would delete merchant profile for user {}", userId);
            }

            log.info("User data deletion simulated for user {} of type {}", userId, userType);
        } catch (RuntimeException e) {
            log.error("Error deleting user data for user {}: {}", userId, e.getMessage(), e);
            throw new RuntimeException("Failed to delete user data", e);
        }
    }

    @Override
    public void updateConsent(UUID userId, String userType, boolean consent) {
        // Implementation for updating user consent
        log.info("Updating consent for user {} of type {}: {}", userId, userType, consent);
    }

    @Override
    public void updateCookieConsent(UUID userId, String userType, boolean consent) {
        // Implementation for updating cookie consent
        log.info("Updating cookie consent for user {} of type {}: {}", userId, userType, consent);
    }

    private void exportProfileData(PrintWriter writer, UUID userId, String userType) {
        if (UserType.CUSTOMER.name().equals(userType)) {
            Customer customer = customerReadMapper.findById(userId);
            if (customer != null) {
                writer.println("{");
                writer.println("  \"id\": \"" + customer.getId() + "\",");
                writer.println("  \"email\": \"" + customer.getEmail() + "\",");
                writer.println("  \"phone\": \"" + customer.getPhone() + "\",");
                writer.println("  \"firstName\": \"" + customer.getFirstName() + "\",");
                writer.println("  \"lastName\": \"" + customer.getLastName() + "\",");
                writer.println("  \"createdAt\": \"" + customer.getCreatedAt() + "\",");
                writer.println("  \"lastLoginAt\": \"" + customer.getLastLoginAt() + "\"");
                writer.println("}");
            }
        } else if (UserType.MERCHANT.name().equals(userType)) {
            Merchant merchant = merchantReadMapper.findById(userId);
            if (merchant != null) {
                writer.println("{");
                writer.println("  \"id\": \"" + merchant.getId() + "\",");
                writer.println("  \"email\": \"" + merchant.getEmail() + "\",");
                writer.println("  \"phone\": \"" + merchant.getPhone() + "\",");
                writer.println("  \"firstName\": \"" + merchant.getFirstName() + "\",");
                writer.println("  \"lastName\": \"" + merchant.getLastName() + "\",");
                writer.println("  \"businessName\": \"" + merchant.getBusinessName() + "\",");
                writer.println("  \"createdAt\": \"" + merchant.getCreatedAt() + "\",");
                writer.println("  \"lastLoginAt\": \"" + merchant.getLastLoginAt() + "\"");
                writer.println("}");
            }
        }
    }

    private void exportAddressData(PrintWriter writer, UUID userId, String userType) {
        for (Address address : addressReadMapper.findByUserIdAndUserType(userId, Address.UserType.valueOf(userType))) {
            writer.println("{");
            writer.println("  \"id\": \"" + address.getId() + "\",");
            writer.println("  \"addressLine1\": \"" + address.getAddressLine1() + "\",");
            writer.println("  \"addressLine2\": \"" + address.getAddressLine2() + "\",");
            writer.println("  \"city\": \"" + address.getCity() + "\",");
            writer.println("  \"state\": \"" + address.getState() + "\",");
            writer.println("  \"country\": \"" + address.getCountry() + "\",");
            writer.println("  \"zipCode\": \"" + address.getZipCode() + "\",");
            writer.println("  \"createdAt\": \"" + address.getCreatedAt() + "\"");
            writer.println("}");
        }
    }

    private void exportPaymentMethodData(PrintWriter writer, UUID userId, String userType) {
        for (PaymentMethod paymentMethod : paymentMethodReadMapper.findByUserIdAndUserType(userId, PaymentMethod.UserType.valueOf(userType))) {
            writer.println("{");
            writer.println("  \"id\": \"" + paymentMethod.getId() + "\",");
            writer.println("  \"type\": \"" + paymentMethod.getType() + "\",");
            writer.println("  \"cardHolderName\": \"" + paymentMethod.getCardHolderName() + "\",");
            writer.println("  \"last4Digits\": \"" + paymentMethod.getLast4Digits() + "\",");
            writer.println("  \"brand\": \"" + paymentMethod.getBrand() + "\",");
            writer.println("  \"expiryDate\": \"" + paymentMethod.getExpiryDate() + "\",");
            writer.println("  \"createdAt\": \"" + paymentMethod.getCreatedAt() + "\"");
            writer.println("}");
        }
    }

    private void exportLoginHistoryData(PrintWriter writer, UUID userId, String userType) {
        for (LoginHistory history : loginHistoryReadMapper.findByUserAndType(
                userId,
                LoginHistory.UserType.valueOf(userType),
                100,
                0)) {
            writer.println("{");
            writer.println("  \"id\": \"" + history.getId() + "\",");
            writer.println("  \"loginTimestamp\": \"" + history.getLoginTimestamp() + "\",");
            writer.println("  \"ipAddress\": \"" + history.getIpAddress() + "\",");
            writer.println("  \"status\": \"" + history.getStatus() + "\",");
            writer.println("  \"failureReason\": \"" + history.getFailureReason() + "\"");
            writer.println("}");
        }
    }

    private void exportSecuritySessionData(PrintWriter writer, UUID userId, String userType) {
        for (SecuritySession session : securitySessionReadMapper.findActiveByUser(userId, SecuritySession.UserType.valueOf(userType))) {
            writer.println("{");
            writer.println("  \"id\": \"" + session.getId() + "\",");
            writer.println("  \"ipAddress\": \"" + session.getIpAddress() + "\",");
            writer.println("  \"isActive\": " + session.getIsActive() + ",");
            writer.println("  \"lastActivityAt\": \"" + session.getLastActivityAt() + "\",");
            writer.println("  \"createdAt\": \"" + session.getCreatedAt() + "\"");
            writer.println("}");
        }
    }

    private void exportWishlistData(PrintWriter writer, UUID userId) {
        for (Wishlist wishlist : wishlistReadMapper.findByUserId(userId)) {
            writer.println("{");
            writer.println("  \"id\": \"" + wishlist.getId() + "\",");
            writer.println("  \"name\": \"" + wishlist.getName() + "\",");
            writer.println("  \"description\": \"" + wishlist.getDescription() + "\",");
            writer.println("  \"isShared\": " + wishlist.getIsShared() + ",");
            writer.println("  \"createdAt\": \"" + wishlist.getCreatedAt() + "\",");
            
            // Export wishlist items
            writer.println("  \"items\": [");
            boolean firstItem = true;
            for (WishlistItem item : wishlistItemReadMapper.findByWishlistId(wishlist.getId())) {
                if (!firstItem) writer.println(",");
                writer.print("    {");
                writer.print("\"id\": \"" + item.getId() + "\",");
                writer.print("\"productId\": \"" + item.getProductId() + "\",");
                writer.print("\"productName\": \"" + item.getProductName() + "\",");
                writer.print("\"priceAtAdded\": " + item.getPriceAtAdded() + ",");
                writer.print("\"currentPrice\": " + item.getCurrentPrice() + ",");
                writer.print("\"createdAt\": \"" + item.getCreatedAt() + "\"");
                writer.print("}");
                firstItem = false;
            }
            writer.println();
            writer.println("  ]");
            writer.println("}");
        }
    }

    private void exportLoyaltyData(PrintWriter writer, UUID userId) {
        LoyaltyPoints loyaltyPoints = loyaltyPointsReadMapper.findByUserId(userId);
        if (loyaltyPoints != null) {
            writer.println("{");
            writer.println("  \"id\": \"" + loyaltyPoints.getId() + "\",");
            writer.println("  \"currentBalance\": " + loyaltyPoints.getCurrentBalance() + ",");
            writer.println("  \"totalEarned\": " + loyaltyPoints.getTotalEarned() + ",");
            writer.println("  \"totalRedeemed\": " + loyaltyPoints.getTotalRedeemed() + ",");
            writer.println("  \"tier\": \"" + loyaltyPoints.getTier() + "\",");
            writer.println("  \"referralCode\": \"" + loyaltyPoints.getReferralCode() + "\",");
            writer.println("  \"referralCount\": " + loyaltyPoints.getReferralCount() + ",");
            writer.println("  \"updatedAt\": \"" + loyaltyPoints.getUpdatedAt() + "\"");
            writer.println("}");
        }
    }

    private void exportPreferencesData(PrintWriter writer, UUID userId) {
        UserPreferences preferences = userPreferencesReadMapper.findByUserId(userId);
        if (preferences != null) {
            writer.println("{");
            writer.println("  \"id\": \"" + preferences.getId() + "\",");
            writer.println("  \"language\": \"" + preferences.getLanguage() + "\",");
            writer.println("  \"currency\": \"" + preferences.getCurrency() + "\",");
            writer.println("  \"timezone\": \"" + preferences.getTimezone() + "\",");
            writer.println("  \"theme\": \"" + preferences.getTheme() + "\",");
            writer.println("  \"updatedAt\": \"" + preferences.getUpdatedAt() + "\"");
            writer.println("}");
        }
    }
}