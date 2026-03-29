package com.codesphere.user_service.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageSource messageSource;


    public String getMessage(String key, Object... params) {
        String safeKey = Objects.requireNonNull(key, "message key must not be null");
        Object[] safeParams = params == null ? new Object[0] : params;
        return messageSource.getMessage(safeKey, safeParams, safeKey, LocaleContextHolder.getLocale());
    }


    public String getSuccessMessage(String key, Object... params) {
        return getMessage(key, params);
    }

    public String getErrorMessage(String key, Object... params) {
        return getMessage(key, params);
    }
}
