package com.codesphere.user_service.infrastructure.config.webclient;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import lombok.Data;

@Configuration
@ConfigurationProperties(prefix = "keycloak")
@Data
public class KeycloakConfig {
    private String realm;
    private String resource;
    private boolean bearerOnly;
    private String sslRequired;
    private String authServerUrl;
    private boolean verifyTokenAudience;
}

