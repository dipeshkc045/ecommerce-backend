package com.codesphere.user_service.application.service;

import com.codesphere.user_service.application.service.auth.RegistrationService;
import com.codesphere.user_service.infrastructure.mybatis.mapper.CustomerReadMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test verifying that services can use MyBatis mappers.
 * This test verifies the integration between services and MyBatis read mappers.
 * Note: Full end-to-end tests require proper database schema setup.
 */
@SpringBootTest
@ActiveProfiles("test")
class CustomerRegistrationServiceIntegrationTest {

    @Autowired
    private RegistrationService<?> customerRegistrationService;

    @Autowired
    private CustomerReadMapper customerReadMapper;

    @Test
    void testServiceAndMapperAreAvailable() {
        // Verify both service and mapper are properly configured
        assertThat(customerRegistrationService).isNotNull();
        assertThat(customerReadMapper).isNotNull();
    }

    // Note: Full integration tests with database queries require proper schema setup.
    // This test verifies that both service and mapper are properly configured.
    // Actual database integration tests should be run against a test database.
}

