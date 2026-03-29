package com.codesphere.product.infrastructure;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

        @Bean
        public OpenAPI customOpenAPI() {
                return new OpenAPI()
                                .info(new Info()
                                                .title("Product Catalog Service API")
                                                .version("1.0")
                                                .description("API documentation for the Product Catalog Service")
                                                .contact(new Contact()
                                                                .name("CodeSphere")
                                                                .email("support@codesphere.com"))
                                                .license(new License()
                                                                .name("Apache 2.0")
                                                                .url("http://springdoc.org")))
                                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                                .components(new Components()
                                                .addSecuritySchemes("bearerAuth",
                                                                new SecurityScheme()
                                                                                .type(SecurityScheme.Type.HTTP)
                                                                                .scheme("bearer")
                                                                                .bearerFormat("JWT")));
        }

        @Bean
        public org.springdoc.core.models.GroupedOpenApi productApi() {
                return org.springdoc.core.models.GroupedOpenApi.builder()
                                .group("product-catalog")
                                .pathsToMatch("/api/**")
                                .displayName("Product Catalog Service")
                                .build();
        }
}