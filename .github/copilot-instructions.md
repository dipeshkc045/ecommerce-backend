<!--
Guidance for AI coding agents working on this repository.
Keep this file concise and specific to this codebase — avoid generic advice.
-->

# Copilot / AI Agent Instructions

Summary
- This is a Java 21, Spring Boot multi-module microservices monorepo using an event-driven architecture (Kafka, Schema Registry). Key modules include `api-gateway`, `user-service`, `product-catalog-service`, `inventory-service`, `order-service`, and shared event contracts described in the top-level `README.md`.

What to know (big picture)
- The system is event-driven: services publish/consume domain events via Kafka topics (see event catalog in root `README.md`). Events are modeled as Java records and sealed interfaces (modern Java 21 features).
- Clean architecture layers are used inside services: `presentation` → `application` → `domain` → `infrastructure` (use these folders as the canonical places to add controllers, use-cases, domain logic, and adapters).
- API Gateway centralizes routing, swagger aggregation and fallbacks. Configuration lives in `api-gateway/src/main/resources/application.yml` and fallback code in `api-gateway/src/main/java/.../FallbackConfig.java`.

Project-specific conventions
- Java 21 features are expected: use `record` types for event DTOs and sealed interfaces for `DomainEvent` hierarchies (see the example `UserRegisteredEvent` in the root README).
- Events and their Kafka topics are authoritative — follow the topic names in the README when producing/consuming events.
- Module names in the filesystem are the source of truth (e.g. `product-catalog-service`, `user-service`; reference the exact folder name when modifying files or CI configs).
- Follow the repository-level package layout and the clean-architecture directories inside each service. New use-cases belong in `application/`, domain types in `domain/`, infra code in `infrastructure/`.

Build / run / debug
- Build whole repo: run the root Gradle wrapper from repo root: `./gradlew clean build`.
- Run a single service: `cd <service-folder> && ./gradlew bootRun` (each module typically includes its own `gradlew` wrapper as well).
- Infrastructure: the root `docker-compose.yml` is used to bring up Kafka, Schema Registry, PostgreSQL, Keycloak, Consul, etc. Quick start from README:
  - `docker-compose up -d`
  - If a convenience `start-services.sh` is missing, start modules individually via `./gradlew :user-service:bootRun` or use Docker Compose + `docker-compose up <service>`.
- Tests: `./gradlew test` (root runs all module tests). For module-scoped tests, `cd user-service && ./gradlew test`.

Integration points & important files to inspect
- Kafka topics & schemas: consult the Event Catalog in root `README.md` and the service `infrastructure` packages for producers/consumers.
- Shared contracts: README references an `event-commons` / `event/common` area for domain event definitions (look for `DomainEvent.java`, `user`, `product`, `inventory` event packages).
- API Gateway: `api-gateway/src/main/resources/application.yml`, `src/main/java/.../SwaggerConfig.java`, `FallbackConfig.java`, and `filter/LoggingFilter.java`.
- Security: Keycloak is used for OAuth2/JWT — check Keycloak docs in `user-service/KEYCLOAK_*` files if authentication changes are needed.
- Database migrations/initialization: check `user-service/postgres-init/` and any `init-db.sh` scripts in modules for DB bootstrapping steps.

Patterns & anti-patterns observed
- Prefer producing/consuming typed Java records for events rather than ad-hoc maps/JsonNodes — this repo leans on compile-time safety (sealed interfaces + records).
- Avoid changing topic names casually — they are used across multiple services and in the README event catalog.
- When adding routes to the gateway, update both `application.yml` route entries and the `springdoc` Swagger URLs listed in the gateway config.

Examples (copy/paste friendly)
- Produce an event (pattern):
  ```java
  public record UserRegisteredEvent(EventMetadata metadata, String userId, String email, Instant registeredAt) implements UserEvent {}
  // publish via Spring Kafka template configured in infrastructure layer
  ```
- Add gateway route (in `api-gateway/src/main/resources/application.yml`):
  ```yaml
  - id: order-service
    uri: http://localhost:8082
    predicates: [Path=/order-service/**]
  ```

What the agent should *not* assume
- Do not assume `start-services.sh` or other convenience scripts exist (the README references them but they may be absent). Prefer `docker-compose` and per-module `./gradlew bootRun`.
- Do not rename modules or correct spelling in paths unless instructed.

If you make changes
- Run `./gradlew build` (or module-specific `./gradlew :<module>:build`) and run affected module tests.
- Update README or module-level docs for non-trivial changes (API, topics, routes). Add a short note in the root `README.md` if you add/rename topics or gateway routes.

Questions for the maintainer (if unclear)
- Are there canonical locations for event contract sources beyond the README (sometimes under a `libs` or `event-commons` module)?
- Is there a preferred local startup order for services beyond Docker Compose (useful for integration tests)?

---
If you want, I can iterate on this file to include more specific references (class paths or exact topic names) after scanning the code for `DomainEvent`/`*Event` classes and Kafka producer/consumer beans.
