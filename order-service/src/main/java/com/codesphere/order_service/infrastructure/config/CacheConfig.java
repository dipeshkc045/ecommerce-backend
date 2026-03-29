package com.codesphere.order_service.infrastructure.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * High-performance caching configuration using Caffeine.
 * Provides in-memory caching for frequently accessed data.
 */
@Configuration
@EnableCaching
public class CacheConfig {

    /**
     * Configures Caffeine-based cache manager for optimal performance.
     * Uses modern Caffeine library for better performance than ConcurrentHashMap.
     */
    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();

        // Configure different caches for different data types
        cacheManager.setCaffeine(Caffeine.newBuilder()
            .initialCapacity(100)
            .maximumSize(1000)
            .expireAfterWrite(Duration.ofMinutes(10))
            .weakKeys()
            .recordStats()); // Enable metrics for monitoring

        return cacheManager;
    }

    /**
     * Order-specific cache configuration for high-read scenarios.
     */
    @Bean
    public Caffeine<Object, Object> orderCache() {
        return Caffeine.newBuilder()
            .initialCapacity(200)
            .maximumSize(2000)
            .expireAfterWrite(Duration.ofMinutes(15))
            .recordStats();
    }

    /**
     * User order history cache for performance optimization.
     */
    @Bean
    public Caffeine<Object, Object> userOrdersCache() {
        return Caffeine.newBuilder()
            .initialCapacity(500)
            .maximumSize(5000)
            .expireAfterWrite(Duration.ofMinutes(30))
            .recordStats();
    }
}