package com.codesphere.user_service.shared.constant;

/**
 * Constants for message keys used in messages.properties and errors.properties.
 * Provides type-safe access to message keys.
 */
public final class MessageKeys {

    private MessageKeys() {
        // Private constructor to prevent instantiation
    }

    // ==================== Success Messages ====================

    // User Management
    public static final String USER_CREATED = "user.created";
    public static final String USER_UPDATED = "user.updated";
    public static final String USER_DELETED = "user.deleted";
    public static final String USER_FETCHED = "user.fetched";
    public static final String USER_LIST_FETCHED = "user.list.fetched";

    // Authentication
    public static final String AUTH_LOGIN_SUCCESS = "auth.login.success";
    public static final String AUTH_LOGOUT_SUCCESS = "auth.logout.success";
    public static final String AUTH_REGISTER_SUCCESS = "auth.register.success";
    public static final String AUTH_TOKEN_REFRESHED = "auth.token.refreshed";

    // Profile
    public static final String PROFILE_UPDATED = "profile.updated";
    public static final String PROFILE_FETCHED = "profile.fetched";

    // Address
    public static final String ADDRESS_CREATED = "address.created";
    public static final String ADDRESS_UPDATED = "address.updated";
    public static final String ADDRESS_DELETED = "address.deleted";
    public static final String ADDRESS_FETCHED = "address.fetched";
    public static final String ADDRESS_LIST_FETCHED = "address.list.fetched";

    // Payment Methods
    public static final String PAYMENT_METHOD_CREATED = "payment.method.created";
    public static final String PAYMENT_METHOD_UPDATED = "payment.method.updated";
    public static final String PAYMENT_METHOD_DELETED = "payment.method.deleted";
    public static final String PAYMENT_METHOD_FETCHED = "payment.method.fetched";
    public static final String PAYMENT_METHOD_LIST_FETCHED = "payment.method.list.fetched";
    public static final String PAYMENT_METHOD_SET_DEFAULT = "payment.method.set.default";

    // Wishlist
    public static final String WISHLIST_CREATED = "wishlist.created";
    public static final String WISHLIST_UPDATED = "wishlist.updated";
    public static final String WISHLIST_DELETED = "wishlist.deleted";
    public static final String WISHLIST_FETCHED = "wishlist.fetched";
    public static final String WISHLIST_LIST_FETCHED = "wishlist.list.fetched";
    public static final String WISHLIST_ITEM_ADDED = "wishlist.item.added";
    public static final String WISHLIST_ITEM_REMOVED = "wishlist.item.removed";
    public static final String WISHLIST_SHARE_TOKEN_GENERATED = "wishlist.share.token.generated";

    // MFA
    public static final String MFA_SETUP_SUCCESS = "mfa.setup.success";
    public static final String MFA_VERIFY_SUCCESS = "mfa.verify.success";
    public static final String MFA_ENABLED = "mfa.enabled";
    public static final String MFA_DISABLED = "mfa.disabled";
    public static final String MFA_BACKUP_CODES_GENERATED = "mfa.backup.codes.generated";
    public static final String MFA_BACKUP_CODE_VERIFIED = "mfa.backup.code.verified";

    // OAuth
    public static final String OAUTH_GOOGLE_LOGIN_SUCCESS = "oauth.google.login.success";
    public static final String OAUTH_FACEBOOK_LOGIN_SUCCESS = "oauth.facebook.login.success";
    public static final String OAUTH_APPLE_LOGIN_SUCCESS = "oauth.apple.login.success";
    public static final String OAUTH_ACCOUNT_LINKED = "oauth.account.linked";
    public static final String OAUTH_ACCOUNT_UNLINKED = "oauth.account.unlinked";

    // Password
    public static final String PASSWORD_CHANGED = "password.changed";
    public static final String PASSWORD_RESET_REQUESTED = "password.reset.requested";
    public static final String PASSWORD_RESET_SUCCESS = "password.reset.success";

    // Email Verification
    public static final String EMAIL_VERIFICATION_SENT = "email.verification.sent";
    public static final String EMAIL_VERIFIED = "email.verified";

    // KYC
    public static final String KYC_SUBMITTED = "kyc.submitted";
    public static final String KYC_APPROVED = "kyc.approved";
    public static final String KYC_REJECTED = "kyc.rejected";

    // Preferences
    public static final String PREFERENCES_UPDATED = "preferences.updated";
    public static final String PREFERENCES_FETCHED = "preferences.fetched";

    // Loyalty
    public static final String LOYALTY_POINTS_ADDED = "loyalty.points.added";
    public static final String LOYALTY_POINTS_REDEEMED = "loyalty.points.redeemed";
    public static final String LOYALTY_FETCHED = "loyalty.fetched";

    // Security
    public static final String SECURITY_2FA_ENABLED = "security.2fa.enabled";
    public static final String SECURITY_2FA_DISABLED = "security.2fa.disabled";
    public static final String SECURITY_SESSION_TERMINATED = "security.session.terminated";

    // ==================== Error Messages ====================

    // General Errors
    public static final String ERROR_GENERAL_UNEXPECTED = "error.general.unexpected";
    public static final String ERROR_GENERAL_VALIDATION = "error.general.validation";
    public static final String ERROR_GENERAL_NOT_FOUND = "error.general.not.found";
    public static final String ERROR_GENERAL_CONFLICT = "error.general.conflict";
    public static final String ERROR_GENERAL_UNAUTHORIZED = "error.general.unauthorized";
    public static final String ERROR_GENERAL_FORBIDDEN = "error.general.forbidden";

    // User Errors
    public static final String ERROR_USER_NOT_FOUND = "error.user.not.found";
    public static final String ERROR_USER_EMAIL_EXISTS = "error.user.email.exists";
    public static final String ERROR_USER_USERNAME_EXISTS = "error.user.username.exists";
    public static final String ERROR_USER_INACTIVE = "error.user.inactive";
    public static final String ERROR_USER_LOCKED = "error.user.locked";
    public static final String ERROR_USER_DELETED = "error.user.deleted";

    // Authentication Errors
    public static final String ERROR_AUTH_INVALID_CREDENTIALS = "error.auth.invalid.credentials";
    public static final String ERROR_AUTH_TOKEN_INVALID = "error.auth.token.invalid";
    public static final String ERROR_AUTH_TOKEN_EXPIRED = "error.auth.token.expired";
    public static final String ERROR_AUTH_SESSION_EXPIRED = "error.auth.session.expired";
    public static final String ERROR_AUTH_ALREADY_LOGGED_IN = "error.auth.already.logged.in";

    // Profile Errors
    public static final String ERROR_PROFILE_NOT_FOUND = "error.profile.not.found";
    public static final String ERROR_PROFILE_UPDATE_FAILED = "error.profile.update.failed";

    // Address Errors
    public static final String ERROR_ADDRESS_NOT_FOUND = "error.address.not.found";
    public static final String ERROR_ADDRESS_LIMIT_EXCEEDED = "error.address.limit.exceeded";
    public static final String ERROR_ADDRESS_DEFAULT_REQUIRED = "error.address.default.required";

    // Payment Method Errors
    public static final String ERROR_PAYMENT_METHOD_NOT_FOUND = "error.payment.method.not.found";
    public static final String ERROR_PAYMENT_METHOD_ALREADY_DEFAULT = "error.payment.method.already.default";
    public static final String ERROR_PAYMENT_METHOD_INVALID = "error.payment.method.invalid";

    // Wishlist Errors
    public static final String ERROR_WISHLIST_NOT_FOUND = "error.wishlist.not.found";
    public static final String ERROR_WISHLIST_ITEM_NOT_FOUND = "error.wishlist.item.not.found";
    public static final String ERROR_WISHLIST_ACCESS_DENIED = "error.wishlist.access.denied";
    public static final String ERROR_WISHLIST_SHARE_TOKEN_INVALID = "error.wishlist.share.token.invalid";

    // MFA Errors
    public static final String ERROR_MFA_ALREADY_ENABLED = "error.mfa.already.enabled";
    public static final String ERROR_MFA_NOT_ENABLED = "error.mfa.not.enabled";
    public static final String ERROR_MFA_CODE_INVALID = "error.mfa.code.invalid";
    public static final String ERROR_MFA_BACKUP_CODE_INVALID = "error.mfa.backup.code.invalid";
    public static final String ERROR_MFA_SETUP_FAILED = "error.mfa.setup.failed";

    // OAuth Errors
    public static final String ERROR_OAUTH_INVALID_TOKEN = "error.oauth.invalid.token";
    public static final String ERROR_OAUTH_PROVIDER_NOT_SUPPORTED = "error.oauth.provider.not.supported";
    public static final String ERROR_OAUTH_ACCOUNT_ALREADY_LINKED = "error.oauth.account.already.linked";
    public static final String ERROR_OAUTH_ACCOUNT_NOT_LINKED = "error.oauth.account.not.linked";

    // GDPR
    public static final String GDPR_DATA_EXPORTED = "gdpr.data.exported";
    public static final String GDPR_DATA_DELETED = "gdpr.data.deleted";
    public static final String GDPR_CONSENT_UPDATED = "gdpr.consent.updated";
    public static final String GDPR_COOKIE_CONSENT_UPDATED = "gdpr.cookie.consent.updated";

    // Password Errors
    public static final String ERROR_PASSWORD_INVALID = "error.password.invalid";
    public static final String ERROR_PASSWORD_MISMATCH = "error.password.mismatch";
    public static final String ERROR_PASSWORD_WEAK = "error.password.weak";
    public static final String ERROR_PASSWORD_SAME_AS_OLD = "error.password.same.as.old";
    public static final String ERROR_PASSWORD_RESET_TOKEN_INVALID = "error.password.reset.token.invalid";

    // Email Errors
    public static final String ERROR_EMAIL_NOT_VERIFIED = "error.email.not.verified";
    public static final String ERROR_EMAIL_VERIFICATION_TOKEN_INVALID = "error.email.verification.token.invalid";
    public static final String ERROR_EMAIL_ALREADY_VERIFIED = "error.email.already.verified";
    public static final String ERROR_EMAIL_SEND_FAILED = "error.email.send.failed";

    // KYC Errors
    public static final String ERROR_KYC_NOT_FOUND = "error.kyc.not.found";
    public static final String ERROR_KYC_ALREADY_SUBMITTED = "error.kyc.already.submitted";
    public static final String ERROR_KYC_ALREADY_APPROVED = "error.kyc.already.approved";
    public static final String ERROR_KYC_PENDING = "error.kyc.pending";
    public static final String ERROR_KYC_REJECTED = "error.kyc.rejected";
    public static final String ERROR_KYC_DOCUMENT_INVALID = "error.kyc.document.invalid";

    // Preferences Errors
    public static final String ERROR_PREFERENCES_NOT_FOUND = "error.preferences.not.found";

    // Loyalty Errors
    public static final String ERROR_LOYALTY_NOT_FOUND = "error.loyalty.not.found";
    public static final String ERROR_LOYALTY_INSUFFICIENT_POINTS = "error.loyalty.insufficient.points";
    public static final String ERROR_LOYALTY_POINTS_INVALID = "error.loyalty.points.invalid";

    // Security Errors
    public static final String ERROR_SECURITY_2FA_ALREADY_ENABLED = "error.security.2fa.already.enabled";
    public static final String ERROR_SECURITY_2FA_NOT_ENABLED = "error.security.2fa.not.enabled";
    public static final String ERROR_SECURITY_2FA_CODE_INVALID = "error.security.2fa.code.invalid";
    public static final String ERROR_SECURITY_SESSION_NOT_FOUND = "error.security.session.not.found";

    // Validation Errors
    public static final String ERROR_VALIDATION_REQUIRED = "error.validation.required";
    public static final String ERROR_VALIDATION_INVALID_EMAIL = "error.validation.invalid.email";
    public static final String ERROR_VALIDATION_INVALID_PHONE = "error.validation.invalid.phone";
    public static final String ERROR_VALIDATION_INVALID_TYPE = "error.validation.invalid.type";
    public static final String ERROR_VALIDATION_CONSTRAINT = "error.validation.constraint";

    // Data Integrity Errors
    public static final String ERROR_DATA_INTEGRITY_DUPLICATE = "error.data.integrity.duplicate";
    public static final String ERROR_DATA_INTEGRITY_FOREIGN_KEY = "error.data.integrity.foreign.key";
    public static final String ERROR_DATA_INTEGRITY_NOT_NULL = "error.data.integrity.not.null";

    // HTTP Errors
    public static final String ERROR_HTTP_METHOD_NOT_SUPPORTED = "error.http.method.not.supported";
    public static final String ERROR_HTTP_MEDIA_TYPE_NOT_SUPPORTED = "error.http.media.type.not.supported";
    public static final String ERROR_HTTP_MESSAGE_NOT_READABLE = "error.http.message.not.readable";
    public static final String ERROR_HTTP_ENDPOINT_NOT_FOUND = "error.http.endpoint.not.found";
}
