# API Gateway

Central API Gateway for the E-commerce Microservices Platform using Spring Cloud Gateway.

## Features

- **Centralized Entry Point**: Single entry point for all microservices
- **Unified Swagger UI**: View all microservice APIs from one interface with dropdown selection
- **Request Routing**: Intelligent routing to appropriate microservices
- **Load Balancing**: Distribute requests across service instances
- **Circuit Breaker**: Fault tolerance with fallback responses
- **CORS Configuration**: Global CORS support for frontend applications
- **Request Logging**: Comprehensive logging of all API requests

## Architecture

```
Client → API Gateway (Port 9000) → Microservices
                                  ├─ Product Service (Port 8081)
                                  └─ User Service (Port 8080)
```

## Getting Started

### Prerequisites

- Java 21
- Gradle 8.x
- Running microservices (Product Service on 8081, User Service on 8080)

### Running the Gateway

```bash
./gradlew bootRun
```

The API Gateway will start on port **9000**.

## Accessing Services

### Through API Gateway

All microservices are accessible through the gateway with service-specific prefixes:

**Product Service:**
- `http://localhost:9000/product-service/api/products`
- `http://localhost:9000/product-service/api/categories`
- `http://localhost:9000/product-service/api/inventory`

**User Service:**
- `http://localhost:9000/user-service/api/customers`
- `http://localhost:9000/user-service/api/profile`
- `http://localhost:9000/user-service/api/addresses`

### Swagger UI

Access the centralized Swagger UI at:

**http://localhost:9000/swagger-ui.html**

Features:
- **Service Dropdown**: Select which microservice's APIs to view
- **Interactive Testing**: Test APIs directly from the browser
- **Comprehensive Documentation**: All endpoints, schemas, and examples

## Configuration

### Routes

Routes are configured in `application.yml`:

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: product-service
          uri: http://localhost:8081
          predicates:
            - Path=/product-service/**
```

### Swagger URLs

Swagger endpoints are configured to aggregate all microservices:

```yaml
springdoc:
  swagger-ui:
    urls:
      - name: Product Catalog Service
        url: http://localhost:8081/api-docs
      - name: User Service
        url: http://localhost:8080/api-docs
```

### Adding New Microservices

To add a new microservice to the gateway:

1. **Add Route** in `application.yml`:
```yaml
- id: order-service
  uri: http://localhost:8082
  predicates:
    - Path=/order-service/**
  filters:
    - RewritePath=/order-service/(?<segment>.*), /$\{segment}
```

2. **Add Swagger URL**:
```yaml
- name: Order Service
  url: http://localhost:8082/api-docs
```

3. **Add Fallback** in `FallbackConfig.java`:
```java
.andRoute(GET("/fallback/order-service"), request ->
    ServerResponse.status(HttpStatus.SERVICE_UNAVAILABLE)
        .bodyValue("Order Service is currently unavailable."))
```

## Circuit Breaker

The gateway includes circuit breaker configuration for fault tolerance:

- Automatically detects service failures
- Provides fallback responses
- Prevents cascading failures

Fallback endpoints:
- `/fallback/product-service`
- `/fallback/user-service`

## CORS Configuration

Global CORS is enabled for all routes:

```yaml
globalcors:
  cors-configurations:
    '[/**]':
      allowedOrigins: "*"
      allowedMethods: [GET, POST, PUT, DELETE, OPTIONS]
```

## Monitoring

Health and metrics endpoints:

- **Health**: `http://localhost:9000/actuator/health`
- **Gateway Routes**: `http://localhost:9000/actuator/gateway/routes`

## Project Structure

```
api-gateway/
├── src/main/java/com/codesphere/gateway/
│   ├── ApiGatewayApplication.java       # Main application
│   ├── config/
│   │   ├── SwaggerConfig.java           # Swagger configuration
│   │   └── FallbackConfig.java          # Circuit breaker fallbacks
│   └── filter/
│       └── LoggingFilter.java           # Request/response logging
├── src/main/resources/
│   └── application.yml                  # Gateway configuration
├── build.gradle                         # Dependencies
└── README.md                            # This file
```

## Dependencies

- Spring Cloud Gateway
- Spring WebFlux
- SpringDoc OpenAPI (WebFlux)
- Lombok

## Build

```bash
./gradlew clean build
```

## Docker

Build Docker image:
```bash
docker build -t ecommerce/api-gateway:latest .
```

Run with Docker Compose:
```bash
docker-compose up api-gateway
```

## Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| SERVER_PORT | 9000 | Gateway port |
| PRODUCT_SERVICE_URL | http://localhost:8081 | Product service URL |
| USER_SERVICE_URL | http://localhost:8080 | User service URL |

## Troubleshooting

### Service Not Reachable

1. Ensure microservices are running
2. Check service URLs in `application.yml`
3. Verify network connectivity

### Swagger UI Not Loading

1. Ensure microservices expose `/api-docs` endpoint
2. Check CORS configuration
3. Verify service URLs are accessible

## License

Apache 2.0
