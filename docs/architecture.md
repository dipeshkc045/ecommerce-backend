# E-commerce Microservices Architecture Documentation

## System Overview

This document provides detailed architectural diagrams and event flow documentation for the event-driven ecommerce microservices system.

## High-Level System Architecture

```mermaid
graph TB
    subgraph "Client Layer"
        WEB[Web/Mobile Clients]
        API[API Gateway - Port 3000]
    end

    subgraph "Microservices Layer"
        US[User Service - Port 3002]
        PS[Product Catalog Service - Port 3003]
        IS[Inventory Service - Port 3004]
        OS[Order Service - Port 3001]
        NS[Notification Service - Port 3006]
    end

    subgraph "Infrastructure Layer"
        KC[Kafka Cluster - Port 3013]
        SR[Schema Registry - Port 3014]
        KUI[Kafka UI - Port 3015]
        DB[(PostgreSQL - Port 3010)]
        KC_DB[(Keycloak DB - Port 3011)]
        ZK[Zookeeper - Port 3012]
        CONSUL[Consul - Port 3016]
    end

    subgraph "External Services"
        KEYCLOAK[Keycloak IAM - Port 3005]
    end

    WEB --> API
    API --> US
    API --> PS
    API --> IS
    API --> OS

    US --> KC
    PS --> KC
    IS --> KC
    OS --> KC
    NS --> KC

    KC --> NS
    KC --> US
    KC --> PS
    KC --> IS
    KC --> OS

    US --> DB
    PS --> DB
    IS --> DB
    OS --> DB

    KEYCLOAK --> KC_DB
    API --> KEYCLOAK

    KC --> SR
    KC --> ZK
    KUI --> KC
    KUI --> SR

    US --> CONSUL
    PS --> CONSUL
    IS --> CONSUL
    OS --> CONSUL
    NS --> CONSUL
    API --> CONSUL
```

## Event-Driven Communication Architecture

```mermaid
graph TD
    subgraph "Event Producers"
        US_P[User Service<br/>Producers]
        PS_P[Product Service<br/>Producers]
        IS_P[Inventory Service<br/>Producers]
        OS_P[Order Service<br/>Producers]
    end

    subgraph "Kafka Topics"
        UE[User Events<br/>user-registered<br/>user-updated<br/>user-deleted<br/>password-changed<br/>preferences-updated]
        PE[Product Events<br/>product-created<br/>product-updated<br/>product-deleted<br/>price-changed<br/>stock-updated]
        IE[Inventory Events<br/>stock-reserved<br/>stock-released<br/>stock-replenished<br/>low-stock-alert]
        OE[Order Events<br/>order-placed<br/>order-confirmed<br/>order-cancelled<br/>order-shipped<br/>order-delivered]
    end

    subgraph "Event Consumers"
        US_C[User Service<br/>Consumers]
        PS_C[Product Service<br/>Consumers]
        IS_C[Inventory Service<br/>Consumers]
        OS_C[Order Service<br/>Consumers]
        NS_C[Notification Service<br/>Consumers]
    end

    US_P --> UE
    PS_P --> PE
    IS_P --> IE
    OS_P --> OE

    UE --> US_C
    UE --> NS_C
    UE --> IS_C

    PE --> PS_C
    PE --> NS_C
    PE --> IS_C

    IE --> IS_C
    IE --> NS_C
    IE --> OS_C

    OE --> OS_C
    OE --> NS_C
    OE --> US_C
    OE --> PS_C
```

## Key Business Process Flows

### User Registration Flow

```mermaid
sequenceDiagram
    participant Client
    participant API_GW as API Gateway
    participant US as User Service
    participant Kafka
    participant IS as Inventory Service
    participant NS as Notification Service

    Client->>API_GW: POST /users/register
    API_GW->>US: Forward request
    US->>US: Validate & create user
    US->>Kafka: Publish UserRegisteredEvent
    US->>API_GW: Return success
    API_GW->>Client: Return response

    Kafka->>IS: Consume UserRegisteredEvent
    IS->>IS: Initialize user inventory preferences

    Kafka->>NS: Consume UserRegisteredEvent
    NS->>NS: Send welcome notification
```

### Product Purchase Flow

```mermaid
sequenceDiagram
    participant Client
    participant API_GW as API Gateway
    participant OS as Order Service
    participant Kafka
    participant IS as Inventory Service
    participant PS as Product Service
    participant NS as Notification Service

    Client->>API_GW: POST /orders
    API_GW->>OS: Forward order request
    OS->>Kafka: Publish OrderPlacedEvent
    OS->>IS: Reserve inventory (sync call)
    IS->>IS: Check & reserve stock
    IS->>Kafka: Publish StockReservedEvent
    OS->>OS: Confirm order
    OS->>API_GW: Return order confirmation
    API_GW->>Client: Return response

    Kafka->>PS: Consume OrderPlacedEvent
    PS->>PS: Update product popularity metrics

    Kafka->>NS: Consume OrderPlacedEvent
    NS->>NS: Send order confirmation email

    Kafka->>NS: Consume StockReservedEvent
    NS->>NS: Send inventory alert if low stock
```

### Inventory Management Flow

```mermaid
sequenceDiagram
    participant Supplier
    participant IS as Inventory Service
    participant Kafka
    participant PS as Product Service
    participant NS as Notification Service

    Supplier->>IS: POST /inventory/replenish
    IS->>IS: Update stock levels
    IS->>Kafka: Publish StockReplenishedEvent
    IS->>Supplier: Return success

    Kafka->>PS: Consume StockReplenishedEvent
    PS->>PS: Update product availability status

    Kafka->>NS: Consume StockReplenishedEvent
    NS->>NS: Send restock notifications to subscribers

    IS->>IS: Check stock thresholds
    IS->>Kafka: Publish LowStockAlertEvent (if applicable)
    Kafka->>NS: Consume LowStockAlertEvent
    NS->>NS: Alert administrators
```

## Service Dependencies and Communication Patterns

### Synchronous Communication
- API Gateway → Microservices (HTTP REST)
- Service-to-Service calls for immediate responses (e.g., inventory checks during order placement)

### Asynchronous Communication
- All business events flow through Kafka
- Eventual consistency across services
- Decoupled service interactions

### Data Consistency
- Each service owns its data
- Events provide eventual consistency
- Saga pattern for complex transactions (future implementation)

## Infrastructure Components

### Kafka Configuration
- **Broker**: Single node for development (kafka:29092 internal, localhost:3013 external)
- **Topics**: Auto-created with replication factor 1
- **Schema Registry**: For event schema evolution
- **Kafka UI**: Monitoring and management interface

### Database
- **PostgreSQL**: Shared database with schema separation per service
- **Connection Pooling**: Configured per service

### Service Discovery
- **Consul**: Service registration and health checks
- **Load Balancing**: Through API Gateway routes

### Security
- **Keycloak**: OAuth2/OpenID Connect
- **JWT Validation**: At API Gateway level
- **Service-to-Service**: Mutual TLS (future)

## Deployment Architecture

```mermaid
graph TB
    subgraph "Docker Network"
        subgraph "Services"
            API_GW[API Gateway<br/>Container]
            US[User Service<br/>Container]
            PS[Product Service<br/>Container]
            IS[Inventory Service<br/>Container]
            OS[Order Service<br/>Container]
            NS[Notification Service<br/>Container]
        end

        subgraph "Infrastructure"
            KAFKA[Kafka<br/>Container]
            POSTGRES[PostgreSQL<br/>Container]
            KEYCLOAK[Keycloak<br/>Container]
            CONSUL[Consul<br/>Container]
        end
    end

    subgraph "External"
        CLIENT[Client Applications]
    end

    CLIENT --> API_GW
    API_GW --> US
    API_GW --> PS
    API_GW --> IS
    API_GW --> OS

    US --> KAFKA
    PS --> KAFKA
    IS --> KAFKA
    OS --> KAFKA
    NS --> KAFKA

    US --> POSTGRES
    PS --> POSTGRES
    IS --> POSTGRES
    OS --> POSTGRES

    API_GW --> KEYCLOAK
    US --> CONSUL
    PS --> CONSUL
    IS --> CONSUL
    OS --> CONSUL
    NS --> CONSUL
```

## Monitoring and Observability

- **Health Checks**: Spring Boot Actuator endpoints
- **Metrics**: Micrometer with Prometheus (future)
- **Logging**: Structured logging with correlation IDs
- **Tracing**: Distributed tracing with Brave (configured)

## Scaling Considerations

- **Horizontal Scaling**: Services can be scaled independently
- **Kafka Partitioning**: Topics partitioned by business keys
- **Database Sharding**: Future consideration for high volume
- **API Gateway**: Load balancing and rate limiting

## Future Enhancements

- **CQRS Pattern**: Separate read/write models
- **Event Sourcing**: Complete audit trail
- **Saga Orchestration**: Complex transaction management
- **API Composition**: GraphQL federation
- **Service Mesh**: Istio for advanced traffic management