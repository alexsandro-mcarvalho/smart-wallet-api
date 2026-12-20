## Project overview

This is a REST API for investment portfolio management,
built with Java 25 and Spring Boot 4.

## Project structure

The project follows a layered architecture. The base package is
`src/main/java/com/project/smart_wallet/`.

- `controller/`: REST endpoints and OpenAPI contracts.
- `service/`: Application logic and orchestration.
- `domain/`: Domain entities, enums, and business rules.
- `repository/`: Database access using Spring Data JPA.
- `dto/`: Request and response objects.
- `mapper/`: Conversions between entities and DTOs.
- `cache/`: Cache contracts and Redis implementations.
- `client/`: External API integrations.
- `config/`: Application and infrastructure configuration.
- `scheduler/`: Scheduled tasks for asset price updates.

Database migrations are located in `src/main/resources/db/migration/`.
Tests are located in `src/test/java/com/project/smart_wallet/`.

## Code formatting
The project uses Spotless to enforce code formatting rules and follows the Palantir Java Format conventions.
After modifying Java code follow this steps:

- Run ./mvnw spotless:check to check for formatting violations.
- If violations are detected, run ./mvnw spotless:apply
- Then rerun ./mvnw spotless:check.

## Commit conventions
- Reference `[Testing guidelines](docs/testing-guidelines.md)` for detailed commits conventions.

## Test conventions
- Reference `[Commit guidelines](docs/commit-guidelines.md)` for detailed test conventions.


