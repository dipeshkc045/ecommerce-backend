package com.codesphere.inventory_service.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * Service for retrieving messages from properties files.
 * Supports internationalization through MessageSource.
 */
@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageSource messageSource;

    public String getMessage(String key) {
        return getMessage(key, (Object[]) null);
    }

    public String getMessage(String key, Object... params) {
        Locale locale = LocaleContextHolder.getLocale();
        return messageSource.getMessage(key, params, key, locale);
    }

    public String getSuccessMessage(String key) {
        return getMessage(key);
    }

    public String getSuccessMessage(String key, Object... params) {
        return getMessage(key, params);
    }

    public String getErrorMessage(String key) {
        return getMessage(key);
    }

    public String getErrorMessage(String key, Object... params) {
        return getMessage(key, params);
    }
}
