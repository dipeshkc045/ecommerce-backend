package com.codesphere.order_service.application.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

import java.util.function.Supplier;

/**
 * Base service class providing common functionality and clean code patterns.
 * Implements transactional execution patterns and error handling.
 */
@Slf4j
@Transactional(readOnly = true)
public abstract class BaseService {

    /**
     * Executes a transactional operation with proper error handling.
     * Provides clean pattern for database operations.
     */
    @Transactional
    protected <T> T executeInTransaction(Supplier<T> operation) {
        try {
            return operation.get();
        } catch (Exception e) {
            log.error("Error executing transactional operation", e);
            throw e;
        }
    }

    /**
     * Executes a transactional operation without return value.
     */
    @Transactional
    protected void executeInTransaction(Runnable operation) {
        try {
            operation.run();
        } catch (Exception e) {
            log.error("Error executing transactional operation", e);
            throw e;
        }
    }

    /**
     * Validates business rules in a clean, reusable way.
     */
    protected void validateBusinessRule(boolean condition, String errorMessage) {
        if (!condition) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    /**
     * Common pattern for entity not found scenarios.
     */
    protected <T> T requireNotNull(T entity, String entityName, Object id) {
        if (entity == null) {
            throw new RuntimeException(entityName + " not found: " + id);
        }
        return entity;
    }
}