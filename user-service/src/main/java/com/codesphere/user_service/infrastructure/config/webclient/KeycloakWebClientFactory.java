package com.codesphere.user_service.infrastructure.config.webclient;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Objects;

@Component
@RequiredArgsConstructor
public class KeycloakWebClientFactory {

    @Value("${keycloak.auth-server-url}")
    private String keycloakBaseUrl;

    public WebClient create() {
        return WebClient.builder()
                .baseUrl(Objects.requireNonNull(keycloakBaseUrl, "keycloak.auth-server-url must not be null"))
                .build();
    }
}
