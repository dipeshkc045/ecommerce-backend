package com.codesphere.user_service.infrastructure.mybatis;

import com.codesphere.user_service.infrastructure.mybatis.mapper.MerchantReadMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test for MerchantReadMapper.
 * Verifies that MyBatis mapper is properly configured and can be used.
 */
@SpringBootTest
@ActiveProfiles("test")
class MerchantReadMapperTest {

    @Autowired
    private MerchantReadMapper merchantReadMapper;

    @Test
    void testMapperIsInjected() {
        // Verify MyBatis mapper is properly configured and injected
        assertThat(merchantReadMapper).isNotNull();
    }

    // Note: Database query tests require proper schema setup.
    // These tests verify that the mapper is properly configured and injected.
    // Full integration tests with actual database queries should be run
    // against a test database with proper schema.
}

