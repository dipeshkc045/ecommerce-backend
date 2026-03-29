# E-commerce Microservices - Event-Driven Architecture

Modern event-driven microservices built with **Java 21**, **Spring Boot 3.4.0**, and **Apache Kafka**.

## 🏗️ Architecture

This project implements a **clean architecture** with **event-driven communication** using Kafka for asynchronous, scalable, and resilient microservices.

### Services

| Service | Port | Description | Status |
|---------|------|-------------|--------|
| **API Gateway** | 3000 | Entry point, routing, security | ✅ Upgraded |
| **User Service** | 3002 | User management, authentication | ✅ Event-Driven |
| **Product Catalog** | 3003 | Product management | 🔄 In Progress |
| **Inventory Service** | 3004 | Stock management | ✅ Event-Driven |
| **Order Service** | 3001 | Order processing | ✅ Event-Driven |
| **Notification Service** | 3006 | Email notifications | ✅ Event-Driven |

### Infrastructure

| Component | Port | Purpose |
|-----------|------|---------|
| **Kafka** | 3013 | Event streaming platform |
| **Kafka UI** | 3015 | Kafka monitoring & management |
| **Schema Registry** | 3014 | Event schema management |
| **PostgreSQL** | 5433 | Application database |
| **Keycloak** | 3005 | Authentication & authorization |
| **Consul** | 8500 | Service discovery |

## 🚀 Quick Start

### Prerequisites
- Java 21+
- Docker & Docker Compose

### Start All Services

```bash
# Start infrastructure (Kafka, PostgreSQL, Keycloak, etc.)
docker-compose up -d

# Wait for services to be ready (~30 seconds)
./start-services.sh
```

### Stop Services

```bash
./stop-services.sh
docker-compose down
```

## SonarQube (Gradle)

Run SonarQube analysis via Gradle:

```bash
export SONAR_HOST_URL="https://<your-sonarqube-host>"
export SONAR_PROJECT_KEY="<your-project-key>"
export SONAR_TOKEN="<your-token>"

./gradlew sonarqube
```

Note: `./gradlew sonarqube` is skipped automatically if `SONAR_TOKEN` is not set.

## 📊 Monitoring & Management

### Kafka UI
Access the Kafka UI for real-time monitoring:
```
http://localhost:8090
```

Features:
- Topic management and browsing
- Consumer group monitoring
- Message inspection
- Schema registry integration
- Cluster health metrics

### Service Health Checks

```bash
# API Gateway
curl http://localhost:3000/actuator/health

# User Service
curl http://localhost:3002/actuator/health

# Product Service
curl http://localhost:3003/actuator/health
```

### Swagger API Documentation

```
http://localhost:3000/swagger-ui.html
```

## 🎯 Event-Driven Architecture

### Event Catalog

#### User Events
| Event | Topic | Description |
|-------|-------|-------------|
| `UserRegisteredEvent` | user-registered | New user registration |
| `UserUpdatedEvent` | user-updated | Profile updates |
| `UserDeletedEvent` | user-deleted | User deletion |
| `PasswordChangedEvent` | password-changed | Password changes |
| `PreferencesUpdatedEvent` | preferences-updated | Preference updates |

#### Product Events
| Event | Topic | Description |
|-------|-------|-------------|
| `ProductCreatedEvent` | product-created | New product creation |
| `ProductUpdatedEvent` | product-updated | Product updates |
| `ProductDeletedEvent` | product-deleted | Product deletion |
| `PriceChangedEvent` | price-changed | Price modifications |
| `StockUpdatedEvent` | stock-updated | Inventory changes |

#### Inventory Events
| Event | Topic | Description |
|-------|-------|-------------|
| `StockReservedEvent` | stock-reserved | Stock reservation for orders |
| `StockReleasedEvent` | stock-released | Reservation cancellation |
| `StockReplenishedEvent` | stock-replenished | New stock arrival |
| `LowStockAlertEvent` | low-stock-alert | Low inventory alerts |

### Event Flow Example

```
User Registration Flow:
1. POST /api/users/register
2. UserService → UserRegisteredEvent → Kafka
3. InventoryService consumes event → Initialize user preferences
4. NotificationService consumes event → Send welcome email
```

## 💻 Modern Java 21 Features

### Records (Immutable DTOs)
All events use Java 21 records for conciseness and immutability:

```java
public record UserRegisteredEvent(
    EventMetadata metadata,
    String userId,
    String email,
    String userType,
    Instant registeredAt
) implements UserEvent { }
```

### Sealed Interfaces (Type Safety)
Event hierarchy uses sealed interfaces for compile-time safety:

```java
public sealed interface DomainEvent 
    permits UserEvent, ProductEvent, InventoryEvent, OrderEvent
```

### Pattern Matching
Ready for modern switch expressions:

```java
String processEvent(DomainEvent event) {
    return switch (event) {
        case UserEvent ue -> handleUserEvent(ue);
        case ProductEvent pe -> handleProductEvent(pe);
        // Compiler ensures all cases are covered
    };
}
```

## 🏛️ Clean Architecture

Each service follows clean architecture principles:

```
presentation/     # REST Controllers
    ↓
application/      # Use Cases, DTOs, Services
    ↓
domain/           # Entities, Value Objects, Business Logic
    ↓
infrastructure/   # Kafka, Database, External APIs
```

## 🔧 Technology Stack

- **Java**: 21 (Records, Sealed Classes, Pattern Matching)
- **Spring Boot**: 3.4.0
- **Spring Kafka**: Latest
- **Kafka**: 7.5.0 (Confluent Platform)
- **PostgreSQL**: 16
- **Keycloak**: 23.0
- **Gradle**: Multi-module project

## 📦 Project Structure

```
ecommerce/
├── event-commons/              # Shared event contracts
│   └── src/main/java/com/codesphere/event/common/
│       ├── DomainEvent.java    # Base sealed interface
│       ├── user/               # User events
│       ├── product/            # Product events
│       └── inventory/          # Inventory events
├── user-service/               # User management
├── product-catalog-service/    # Product catalog
├── inventory-service/          # Inventory management
├── api-gateway/                # API Gateway
├── docker-compose.yml          # Infrastructure
└── settings.gradle             # Multi-module config
```

## 🔐 Security

- **OAuth 2.0** with Keycloak
- **JWT** token-based authentication
- **Role-based access control** (RBAC)

## 🧪 Testing

```bash
# Run all tests
./gradlew test

# Run specific service tests
cd user-service && ./gradlew test
```

## 📚 Documentation

- [Implementation Plan](/.gemini/antigravity/brain/8df10695-6499-4cdd-9c1c-18c3223339e1/implementation_plan.md)
- [Walkthrough](/.gemini/antigravity/brain/8df10695-6499-4cdd-9c1c-18c3223339e1/walkthrough.md)
- [Task Tracking](/.gemini/antigravity/brain/8df10695-6499-4cdd-9c1c-18c3223339e1/task.md)

## 🤝 Contributing

This project follows modern Java best practices:
- Use Java 21 features (records, sealed classes)
- Follow clean architecture principles
- Write comprehensive tests
- Use meaningful commit messages

## 📄 License

This project is for educational purposes.
# ecommerce-fullstack
