package com.codesphere.gateway.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Swagger/OpenAPI configuration for API Gateway
 * Provides centralized API documentation for all microservices
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI apiGatewayOpenAPI() {
        // API Gateway Servers
        Server gatewayLocalServer = new Server();
        gatewayLocalServer.setUrl("http://localhost:3000");
        gatewayLocalServer.setDescription("API Gateway - Local Development");

        Server gatewayProductionServer = new Server();
        gatewayProductionServer.setUrl("https://api.ecommerce.com");
        gatewayProductionServer.setDescription("API Gateway - Production");

        // User Service Servers
        Server userServiceLocalServer = new Server();
        userServiceLocalServer.setUrl("http://localhost:3000/user-service");
        userServiceLocalServer.setDescription("User Service - Local Development");

        Server userServiceProductionServer = new Server();
        userServiceProductionServer.setUrl("https://api.ecommerce.com/user-service");
        userServiceProductionServer.setDescription("User Service - Production");

        // Product Service Servers
        Server productServiceLocalServer = new Server();
        productServiceLocalServer.setUrl("http://localhost:3000/product-service");
        productServiceLocalServer.setDescription("Product Catalog Service - Local Development");

        Server productServiceProductionServer = new Server();
        productServiceProductionServer.setUrl("https://api.ecommerce.com/product-service");
        productServiceProductionServer.setDescription("Product Catalog Service - Production");

        // Order Service Servers
        Server orderServiceLocalServer = new Server();
        orderServiceLocalServer.setUrl("http://localhost:3000/order-service");
        orderServiceLocalServer.setDescription("Order Service - Local Development");

        Server orderServiceProductionServer = new Server();
        orderServiceProductionServer.setUrl("https://api.ecommerce.com/order-service");
        orderServiceProductionServer.setDescription("Order Service - Production");

        // Inventory Service Servers
        Server inventoryServiceLocalServer = new Server();
        inventoryServiceLocalServer.setUrl("http://localhost:3000/inventory-service");
        inventoryServiceLocalServer.setDescription("Inventory Service - Local Development");

        Server inventoryServiceProductionServer = new Server();
        inventoryServiceProductionServer.setUrl("https://api.ecommerce.com/inventory-service");
        inventoryServiceProductionServer.setDescription("Inventory Service - Production");

        // Notification Service Servers
        Server notificationServiceLocalServer = new Server();
        notificationServiceLocalServer.setUrl("http://localhost:3000/notification-service");
        notificationServiceLocalServer.setDescription("Notification Service - Local Development");

        Server notificationServiceProductionServer = new Server();
        notificationServiceProductionServer.setUrl("https://api.ecommerce.com/notification-service");
        notificationServiceProductionServer.setDescription("Notification Service - Production");

        Contact contact = new Contact();
        contact.setName("E-commerce Platform Team");
        contact.setEmail("api-team@ecommerce.com");
        contact.setUrl("https://www.ecommerce.com");

        License license = new License()
                .name("Apache 2.0")
                .url("https://www.apache.org/licenses/LICENSE-2.0.html");

        Info info = new Info()
                .title("E-commerce Platform API Gateway")
                .version("1.0.0")
                .description("Centralized API Gateway for all e-commerce microservices. " +
                        "This gateway provides unified access to all microservices including: " +
                        "User Service (authentication, profiles, payments, wishlists), " +
                        "Product Catalog Service, Order Service, Inventory Service, and Notification Service. " +
                        "Use the dropdown above to select which service's APIs to explore. " +
                        "All services are routed through this gateway for unified security and monitoring.")
                .contact(contact)
                .license(license);

        return new OpenAPI()
                .info(info)
                .servers(List.of(
                        gatewayLocalServer, gatewayProductionServer,
                        userServiceLocalServer, userServiceProductionServer,
                        productServiceLocalServer, productServiceProductionServer,
                        orderServiceLocalServer, orderServiceProductionServer,
                        inventoryServiceLocalServer, inventoryServiceProductionServer,
                        notificationServiceLocalServer, notificationServiceProductionServer
                ));
    }
}
