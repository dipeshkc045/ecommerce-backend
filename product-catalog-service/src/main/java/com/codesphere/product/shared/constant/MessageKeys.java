package com.codesphere.product.shared.constant;

/**
 * Constants for message keys.
 * Centralized location for all message keys used in the application.
 */
public final class MessageKeys {

    private MessageKeys() {
        // Private constructor to prevent instantiation
    }

    // Product Success Messages
    public static final String PRODUCT_CREATED = "product.created";
    public static final String PRODUCT_UPDATED = "product.updated";
    public static final String PRODUCT_DELETED = "product.deleted";
    public static final String PRODUCT_FETCHED = "product.fetched";
    public static final String PRODUCT_LIST_FETCHED = "product.list.fetched";

    // Category Success Messages
    public static final String CATEGORY_CREATED = "category.created";
    public static final String CATEGORY_UPDATED = "category.updated";
    public static final String CATEGORY_DELETED = "category.deleted";
    public static final String CATEGORY_FETCHED = "category.fetched";
    public static final String CATEGORY_LIST_FETCHED = "category.list.fetched";

    // Inventory Success Messages
    public static final String INVENTORY_FETCHED = "inventory.fetched";
    public static final String INVENTORY_STOCK_ADDED = "inventory.stock.added";
    public static final String INVENTORY_STOCK_RESERVED = "inventory.stock.reserved";
    public static final String INVENTORY_STOCK_RELEASED = "inventory.stock.released";

    // General Error Messages
    public static final String ERROR_GENERAL_UNEXPECTED = "error.general.unexpected";
    public static final String ERROR_GENERAL_VALIDATION = "error.general.validation";
    public static final String ERROR_GENERAL_NOT_FOUND = "error.general.not.found";
    public static final String ERROR_GENERAL_CONFLICT = "error.general.conflict";
    public static final String ERROR_GENERAL_BAD_REQUEST = "error.general.bad.request";

    // Product Error Messages
    public static final String ERROR_PRODUCT_NOT_FOUND = "error.product.not.found";
    public static final String ERROR_PRODUCT_SKU_EXISTS = "error.product.sku.exists";
    public static final String ERROR_PRODUCT_INVALID_DATA = "error.product.invalid.data";

    // Category Error Messages
    public static final String ERROR_CATEGORY_NOT_FOUND = "error.category.not.found";
    public static final String ERROR_CATEGORY_NAME_EXISTS = "error.category.name.exists";
    public static final String ERROR_CATEGORY_INVALID_DATA = "error.category.invalid.data";

    // Inventory Error Messages
    public static final String ERROR_INVENTORY_NOT_FOUND = "error.inventory.not.found";
    public static final String ERROR_INVENTORY_INSUFFICIENT_STOCK = "error.inventory.insufficient.stock";
    public static final String ERROR_INVENTORY_INVALID_QUANTITY = "error.inventory.invalid.quantity";

    // Validation Error Messages
    public static final String ERROR_VALIDATION_REQUIRED = "error.validation.required";
    public static final String ERROR_VALIDATION_INVALID_TYPE = "error.validation.invalid.type";
    public static final String ERROR_VALIDATION_CONSTRAINT = "error.validation.constraint";

    // HTTP Error Messages
    public static final String ERROR_HTTP_METHOD_NOT_SUPPORTED = "error.http.method.not.supported";
    public static final String ERROR_HTTP_MEDIA_TYPE_NOT_SUPPORTED = "error.http.media.type.not.supported";
    public static final String ERROR_HTTP_MESSAGE_NOT_READABLE = "error.http.message.not.readable";
    public static final String ERROR_HTTP_ENDPOINT_NOT_FOUND = "error.http.endpoint.not.found";

    // Data Integrity Error Messages
    public static final String ERROR_DATA_INTEGRITY_DUPLICATE = "error.data.integrity.duplicate";
    public static final String ERROR_DATA_INTEGRITY_FOREIGN_KEY = "error.data.integrity.foreign.key";
    public static final String ERROR_DATA_INTEGRITY_NOT_NULL = "error.data.integrity.not.null";
}
