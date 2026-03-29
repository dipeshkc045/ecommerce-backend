package com.codesphere.user_service;

import com.codesphere.user_service.infrastructure.mybatis.MyBatisConfig;
import com.codesphere.user_service.infrastructure.mybatis.mapper.CustomerReadMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class UserServiceApplicationTests {

	@Autowired(required = false)
	private MyBatisConfig myBatisConfig;

	@Autowired(required = false)
	private CustomerReadMapper customerReadMapper;

	@Test
	void contextLoads() {
		// Verify Spring context loads successfully with MyBatis integration
		assertThat(myBatisConfig).isNotNull();
	}

	@Test
	void testMyBatisMappersAreAvailable() {
		// Verify MyBatis mappers are properly configured
		assertThat(customerReadMapper).isNotNull();
	}

}
