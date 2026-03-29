package com.codesphere.user_service.infrastructure.redis.impl;

import com.codesphere.user_service.infrastructure.security.rate.RateLimiter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class RedisRateLimiter implements RateLimiter {
    private final RedisTemplate<String, String> redisTemplate;
    private static final int MAX_LOGIN_ATTEMPTS = 5;
    private static final int LOGIN_ATTEMPT_WINDOW_MINUTES = 15;
    private static final int MAX_REGISTRATION_ATTEMPTS = 3;
    private static final int REGISTRATION_ATTEMPT_WINDOW_MINUTES = 60;

    public RedisRateLimiter(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public boolean isLoginAllowed(String identifier) {
        String key = "login:attempts:" + Objects.requireNonNull(identifier, "identifier must not be null");
        ValueOperations<String, String> ops = redisTemplate.opsForValue();
        String attemptsStr = ops.get(key);
        
        if (attemptsStr == null) {
            return true;
        }
        
        int attempts = Integer.parseInt(attemptsStr);
        return attempts < MAX_LOGIN_ATTEMPTS;
    }

    @Override
    public void recordLoginAttempt(String identifier, boolean success) {
        String key = "login:attempts:" + Objects.requireNonNull(identifier, "identifier must not be null");
        ValueOperations<String, String> ops = redisTemplate.opsForValue();
        
        if (success) {
            redisTemplate.delete(key);
        } else {
            String attemptsStr = ops.get(key);
            int attempts = attemptsStr != null ? Integer.parseInt(attemptsStr) + 1 : 1;
            ops.set(
                    Objects.requireNonNull(key),
                    Objects.requireNonNull(String.valueOf(attempts)),
                    LOGIN_ATTEMPT_WINDOW_MINUTES,
                    TimeUnit.MINUTES);
            log.warn("Failed login attempt for {}: {}/{}", identifier, attempts, MAX_LOGIN_ATTEMPTS);
        }
    }

    @Override
    public boolean isRegistrationAllowed(String identifier) {
        String key = "registration:attempts:" + Objects.requireNonNull(identifier, "identifier must not be null");
        ValueOperations<String, String> ops = redisTemplate.opsForValue();
        String attemptsStr = ops.get(key);
        
        if (attemptsStr == null) {
            return true;
        }
        
        int attempts = Integer.parseInt(attemptsStr);
        return attempts < MAX_REGISTRATION_ATTEMPTS;
    }

    @Override
    public void recordRegistrationAttempt(String identifier) {
        String key = "registration:attempts:" + Objects.requireNonNull(identifier, "identifier must not be null");
        ValueOperations<String, String> ops = redisTemplate.opsForValue();
        String attemptsStr = ops.get(key);
        int attempts = attemptsStr != null ? Integer.parseInt(attemptsStr) + 1 : 1;
        ops.set(
                Objects.requireNonNull(key),
                Objects.requireNonNull(String.valueOf(attempts)),
                REGISTRATION_ATTEMPT_WINDOW_MINUTES,
                TimeUnit.MINUTES);
    }

    @Override
    public long getRemainingLoginAttempts(String identifier) {
        String key = "login:attempts:" + Objects.requireNonNull(identifier, "identifier must not be null");
        ValueOperations<String, String> ops = redisTemplate.opsForValue();
        String attemptsStr = ops.get(key);
        
        if (attemptsStr == null) {
            return MAX_LOGIN_ATTEMPTS;
        }
        
        int attempts = Integer.parseInt(attemptsStr);
        return Math.max(0, MAX_LOGIN_ATTEMPTS - attempts);
    }
}

