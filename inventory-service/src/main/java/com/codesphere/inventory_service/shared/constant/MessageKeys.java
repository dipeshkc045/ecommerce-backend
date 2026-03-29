package com.codesphere.inventory_service.shared.constant;

/**
 * Constants for message keys (inventory service).
 */
public final class MessageKeys {

    private MessageKeys() {}

    public static final String INVENTORY_FETCHED = "inventory.fetched";
    public static final String INVENTORY_STOCK_ADDED = "inventory.stock.added";

    // Inventory-specific error keys
    public static final String ERROR_INVENTORY_NOT_FOUND = "error.inventory.not.found";
    public static final String ERROR_INSUFFICIENT_STOCK = "error.inventory.insufficient_stock";

    public static final String ERROR_GENERAL_UNEXPECTED = "error.general.unexpected";
    public static final String ERROR_GENERAL_VALIDATION = "error.general.validation";
    public static final String ERROR_HTTP_ENDPOINT_NOT_FOUND = "error.http.endpoint.not.found";
    public static final String ERROR_VALIDATION_REQUIRED = "error.validation.required";
    public static final String ERROR_VALIDATION_INVALID_TYPE = "error.validation.invalid.type";
    public static final String ERROR_VALIDATION_CONSTRAINT = "error.validation.constraint";
    public static final String ERROR_DATA_INTEGRITY_DUPLICATE = "error.data.integrity.duplicate";
    public static final String ERROR_DATA_INTEGRITY_FOREIGN_KEY = "error.data.integrity.foreign.key";
    public static final String ERROR_DATA_INTEGRITY_NOT_NULL = "error.data.integrity.not.null";
    public static final String ERROR_HTTP_METHOD_NOT_SUPPORTED = "error.http.method.not.supported";
    public static final String ERROR_HTTP_MEDIA_TYPE_NOT_SUPPORTED = "error.http.media.type.not.supported";
    public static final String ERROR_HTTP_MESSAGE_NOT_READABLE = "error.http.message.not.readable";
}
