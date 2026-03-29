package com.codesphere.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

/**
 * Fallback configuration for circuit breaker
 * Provides fallback responses when services are unavailable
 */
@Configuration
public class FallbackConfig {

    @Bean
    public RouterFunction<ServerResponse> fallbackRoutes() {
        return route(GET("/fallback/product-service"), request -> ServerResponse.status(HttpStatus.SERVICE_UNAVAILABLE)
                .bodyValue("Product Service is currently unavailable. Please try again later."))
                .andRoute(GET("/fallback/user-service"),
                        request -> ServerResponse.status(HttpStatus.SERVICE_UNAVAILABLE)
                                .bodyValue("User Service is currently unavailable. Please try again later."));
    }
}
