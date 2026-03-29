# Enterprise Architecture - User Service

## Package Structure

```
com.codesphere.user_service/
├── UserServiceApplication.java
│
├── domain/                          # Domain Layer - Business Logic & Entities
│   ├── common/                      # Shared domain concepts
│   │   └── UserType.java
│   │
│   ├── user/                        # User Domain Module
│   │   ├── entity/
│   │   │   ├── Customer.java
│   │   │   └── Merchant.java
│   │   ├── repository/              # Repository interfaces (Domain contracts)
│   │   │   ├── CustomerRepository.java
│   │   │   └── MerchantRepository.java
│   │   └── service/                 # Domain services (pure business logic)
│   │       ├── UserValidator.java
│   │       └── AccountStatusChecker.java
│   │
│   ├── address/                     # Address Domain Module
│   │   ├── entity/
│   │   │   └── Address.java
│   │   └── repository/
│   │       └── AddressRepository.java
│   │
│   ├── loyalty/                     # Loyalty Domain Module
│   │   ├── entity/
│   │   │   ├── LoyaltyPoints.java
│   │   │   └── LoyaltyTransaction.java
│   │   └── repository/
│   │       ├── LoyaltyPointsRepository.java
│   │       └── LoyaltyTransactionRepository.java
│   │
│   ├── security/                    # Security Domain Module
│   │   ├── entity/
│   │   │   ├── SecuritySession.java
│   │   │   ├── LoginHistory.java
│   │   │   └── SuspiciousActivity.java
│   │   └── repository/
│   │       ├── SecuritySessionRepository.java
│   │       ├── LoginHistoryRepository.java
│   │       └── SuspiciousActivityRepository.java
│   │
│   ├── payment/                     # Payment Domain Module
│   │   ├── entity/
│   │   │   └── PaymentMethod.java
│   │   └── repository/
│   │       └── PaymentMethodRepository.java
│   │
│   ├── wishlist/                    # Wishlist Domain Module
│   │   ├── entity/
│   │   │   ├── Wishlist.java
│   │   │   └── WishlistItem.java
│   │   └── repository/
│   │       ├── WishlistRepository.java
│   │       └── WishlistItemRepository.java
│   │
│   └── preferences/                 # Preferences Domain Module
│       ├── entity/
│       │   └── UserPreferences.java
│       └── repository/
│           └── UserPreferencesRepository.java
│
├── application/                     # Application Layer - Use Cases & Orchestration
│   ├── dto/                         # Data Transfer Objects
│   │   ├── request/                 # Request DTOs
│   │   │   ├── auth/
│   │   │   │   ├── LoginRequest.java
│   │   │   │   ├── PreLoginRequest.java
│   │   │   │   ├── CustomerRegistrationRequest.java
│   │   │   │   └── MerchantRegistrationRequest.java
│   │   │   ├── profile/
│   │   │   │   └── ProfileUpdateRequest.java
│   │   │   ├── address/
│   │   │   │   └── AddressRequest.java
│   │   │   ├── password/
│   │   │   │   ├── PasswordChangeRequest.java
│   │   │   │   ├── PasswordResetRequest.java
│   │   │   │   └── ForgotPasswordRequest.java
│   │   │   └── ...
│   │   ├── response/                # Response DTOs
│   │   │   ├── auth/
│   │   │   │   ├── LoginResponse.java
│   │   │   │   ├── PreLoginResponse.java
│   │   │   │   └── RegistrationResponse.java
│   │   │   ├── profile/
│   │   │   │   └── ProfileResponse.java
│   │   │   ├── address/
│   │   │   │   └── AddressResponse.java
│   │   │   └── ...
│   │   └── common/                  # Common DTOs
│   │       └── ApiResponse.java
│   │
│   ├── service/                     # Application Services (Orchestration)
│   │   ├── auth/                    # Authentication & Authorization
│   │   │   ├── AuthenticationService.java
│   │   │   ├── RegistrationService.java
│   │   │   └── impl/
│   │   │       ├── CustomerRegistrationService.java
│   │   │       └── MerchantRegistrationService.java
│   │   ├── profile/                 # Profile Management
│   │   │   ├── ProfileService.java
│   │   │   └── impl/
│   │   │       └── ProfileServiceImpl.java
│   │   ├── address/                 # Address Management
│   │   │   ├── AddressService.java
│   │   │   └── impl/
│   │   │       └── AddressServiceImpl.java
│   │   ├── loyalty/                 # Loyalty Management
│   │   │   ├── LoyaltyService.java
│   │   │   └── impl/
│   │   │       └── LoyaltyServiceImpl.java
│   │   ├── security/                # Security Management
│   │   │   ├── SecurityService.java
│   │   │   └── impl/
│   │   │       └── SecurityServiceImpl.java
│   │   ├── password/                # Password Management
│   │   │   ├── PasswordManagementService.java
│   │   │   └── impl/
│   │   │       └── PasswordManagementServiceImpl.java
│   │   └── ...
│   │
│   └── mapper/                      # Object Mappers
│       ├── UserMapper.java
│       └── impl/
│           └── UserMapperImpl.java
│
├── infrastructure/                  # Infrastructure Layer - External Concerns
│   ├── config/                      # Configuration
│   │   ├── SecurityConfig.java
│   │   ├── JpaAuditingConfig.java
│   │   ├── RedisConfig.java
│   │   ├── RestTemplateConfig.java
│   │   ├── SwaggerConfig.java
│   │   ├── TotpConfig.java
│   │   ├── KeycloakConfig.java
│   │   └── DataLoader.java
│   │
│   ├── persistence/                 # Persistence Implementations
│   │   ├── jpa/                     # JPA Repository Implementations
│   │   │   ├── user/
│   │   │   │   ├── JpaCustomerRepository.java
│   │   │   │   └── JpaMerchantRepository.java
│   │   │   └── ...
│   │   └── repository/              # Spring Data JPA Repositories (extend domain interfaces)
│   │       └── [Spring Data JPA Repositories]
│   │
│   ├── security/                    # Security Infrastructure
│   │   ├── encoder/
│   │   │   └── PasswordEncoder.java
│   │   └── rate/
│   │       └── RateLimiter.java
│   │
│   ├── keycloak/                    # Keycloak Integration
│   │   ├── IdentityProviderService.java
│   │   └── impl/
│   │       └── KeycloakIdentityProviderService.java
│   │
│   ├── redis/                       # Redis Integration
│   │   └── impl/
│   │       └── RedisRateLimiter.java
│   │
│   └── event/                       # Event Publishing
│       ├── EventPublisherService.java
│       └── impl/
│           └── SpringEventPublisherService.java
│
├── presentation/                    # Presentation Layer - API & Controllers
│   ├── controller/
│   │   ├── auth/
│   │   │   ├── CustomerController.java
│   │   │   ├── MerchantController.java
│   │   │   └── SecurityController.java
│   │   ├── profile/
│   │   │   └── ProfileController.java
│   │   ├── address/
│   │   │   └── AddressController.java
│   │   ├── loyalty/
│   │   │   └── LoyaltyController.java
│   │   ├── password/
│   │   │   └── PasswordController.java
│   │   └── ...
│   │
│   └── filter/                      # Request/Response Filters
│       └── [Future filters]
│
└── shared/                          # Shared - Cross-cutting Concerns
    ├── exception/                   # Exception Handling
    │   ├── BaseException.java
    │   ├── BadRequestException.java
    │   ├── UnauthorizedException.java
    │   ├── ForbiddenException.java
    │   ├── ConflictException.java
    │   ├── ResourceNotFoundException.java
    │   └── GlobalExceptionHandler.java
    │
    ├── util/                        # Utilities
    │   └── IpAddressExtractor.java
    │
    └── constant/                    # Constants
        └── [Future constants]
```

## SOLID Principles Enforcement

### Single Responsibility Principle (SRP)
- Each class has a single, well-defined responsibility
- Domain entities contain only business logic
- Application services orchestrate use cases
- Infrastructure handles external concerns

### Open/Closed Principle (OCP)
- Services are interface-based
- New functionality added through interfaces and implementations
- Strategy pattern for different implementations

### Liskov Substitution Principle (LSP)
- All implementations properly substitute their interfaces
- Repository implementations are interchangeable

### Interface Segregation Principle (ISP)
- Interfaces are focused and specific
- No client depends on methods it doesn't use
- Small, cohesive interfaces

### Dependency Inversion Principle (DIP)
- High-level modules depend on abstractions (interfaces)
- Low-level modules implement abstractions
- Dependency injection throughout

## Layer Responsibilities

### Domain Layer
- Contains business entities and domain logic
- Repository interfaces (contracts)
- Domain services (pure business logic)
- No dependencies on other layers

### Application Layer
- Orchestrates use cases
- Coordinates domain objects
- DTOs for data transfer
- Mappers for object transformation
- Depends only on Domain layer

### Infrastructure Layer
- Implements repository interfaces
- External service integrations
- Configuration
- Technical concerns (persistence, messaging, etc.)
- Depends on Domain and Application layers

### Presentation Layer
- REST controllers
- Request/response handling
- Input validation
- Depends on Application layer

### Shared Layer
- Cross-cutting concerns
- Utilities
- Exceptions
- Constants
- No dependencies on other layers

