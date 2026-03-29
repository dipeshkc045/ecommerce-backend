package com.codesphere.user_service.infrastructure.mybatis;

import com.codesphere.user_service.infrastructure.mybatis.mapper.CustomerReadMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test for CustomerReadMapper.
 * Verifies that MyBatis mapper is properly configured and can be used.
 * Note: Full database integration tests require proper schema setup.
 */
@SpringBootTest
@ActiveProfiles("test")
class CustomerReadMapperTest {

    @Autowired
    private CustomerReadMapper customerReadMapper;

    @Test
    void testMapperIsInjected() {
        // Verify MyBatis mapper is properly configured and injected
        assertThat(customerReadMapper).isNotNull();
    }

    // Note: Database query tests require proper schema setup.
    // These tests verify that the mapper is properly configured and injected.
    // Full integration tests with actual database queries should be run
    // against a test database with proper schema.
}

