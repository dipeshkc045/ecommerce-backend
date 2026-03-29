package com.codesphere.user_service.infrastructure.mybatis;

import com.codesphere.user_service.infrastructure.mybatis.mapper.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class MyBatisConfigurationTest {

    @Autowired(required = false)
    private CustomerReadMapper customerReadMapper;

    @Autowired(required = false)
    private MerchantReadMapper merchantReadMapper;

    @Autowired(required = false)
    private AddressReadMapper addressReadMapper;

    @Autowired(required = false)
    private PaymentMethodReadMapper paymentMethodReadMapper;

    @Autowired(required = false)
    private WishlistReadMapper wishlistReadMapper;

    @Autowired(required = false)
    private WishlistItemReadMapper wishlistItemReadMapper;

    @Autowired(required = false)
    private SecuritySessionReadMapper securitySessionReadMapper;

    @Autowired(required = false)
    private LoginHistoryReadMapper loginHistoryReadMapper;

    @Autowired(required = false)
    private SuspiciousActivityReadMapper suspiciousActivityReadMapper;

    @Autowired(required = false)
    private LoyaltyPointsReadMapper loyaltyPointsReadMapper;

    @Autowired(required = false)
    private LoyaltyTransactionReadMapper loyaltyTransactionReadMapper;

    @Autowired(required = false)
    private UserPreferencesReadMapper userPreferencesReadMapper;

    @Test
    void testMyBatisMappersAreLoaded() {
        // Verify all MyBatis mappers are properly configured and injected
        assertThat(customerReadMapper).isNotNull();
        assertThat(merchantReadMapper).isNotNull();
        assertThat(addressReadMapper).isNotNull();
        assertThat(paymentMethodReadMapper).isNotNull();
        assertThat(wishlistReadMapper).isNotNull();
        assertThat(wishlistItemReadMapper).isNotNull();
        assertThat(securitySessionReadMapper).isNotNull();
        assertThat(loginHistoryReadMapper).isNotNull();
        assertThat(suspiciousActivityReadMapper).isNotNull();
        assertThat(loyaltyPointsReadMapper).isNotNull();
        assertThat(loyaltyTransactionReadMapper).isNotNull();
        assertThat(userPreferencesReadMapper).isNotNull();
    }

    @Test
    void testMyBatisConfigBeanExists() {
        // This test verifies that MyBatis configuration is properly set up
        // If mappers are injected, the configuration is working
        assertThat(customerReadMapper).isNotNull();
    }
}

