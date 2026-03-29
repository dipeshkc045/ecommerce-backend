package com.codesphere.product.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Objects;

/**
 * Service for retrieving messages from properties files.
 * Supports internationalization through MessageSource.
 */
@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageSource messageSource;

    /**
     * Get message by key without parameters
     * 
     * @param key Message key
     * @return Localized message
     */
    public String getMessage(String key) {
        Objects.requireNonNull(key, "key must not be null");
        Locale locale = LocaleContextHolder.getLocale();
        return messageSource.getMessage(key, null, key, locale);
    }

    /**
     * Get message by key with parameters
     * 
     * @param key    Message key
     * @param params Message parameters
     * @return Localized message with parameters replaced
     */
    public String getMessage(String key, Object... params) {
        Objects.requireNonNull(key, "key must not be null");
        Locale locale = LocaleContextHolder.getLocale();
        return messageSource.getMessage(key, params, key, locale);
    }

    /**
     * Get success message
     * 
     * @param key Success message key
     * @return Success message
     */
    public String getSuccessMessage(String key) {
        return getMessage(key);
    }

    /**
     * Get success message with parameters
     * 
     * @param key    Success message key
     * @param params Message parameters
     * @return Success message with parameters
     */
    public String getSuccessMessage(String key, Object... params) {
        return getMessage(key, params);
    }

    /**
     * Get error message
     * 
     * @param key Error message key
     * @return Error message
     */
    public String getErrorMessage(String key) {
        return getMessage(key);
    }

    /**
     * Get error message with parameters
     * 
     * @param key    Error message key
     * @param params Message parameters
     * @return Error message with parameters
     */
    public String getErrorMessage(String key, Object... params) {
        return getMessage(key, params);
    }
}
