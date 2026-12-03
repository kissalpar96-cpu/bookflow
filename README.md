# BookFlow

A microservices-based appointment management SaaS
platform for service-based businesses.

## Project Overview

BookFlow aims to simplify appointment scheduling,
employee availability management, and customer
bookings through a secure multi-tenant platform.

## Project Status

Under active development — Sprint 0.

## Planned Technology Stack

- Java 21
- Spring Boot
- Spring Cloud Gateway
- Spring Security
- Keycloak
- PostgreSQL
- RabbitMQ
- Docker
- Angular (future implementation)

## Architecture

The platform follows a microservices architecture
with independently deployable services, isolated
data ownership, and event-driven communication.

## Local PostgreSQL

Copy `.env.example` to `.env` and replace the three password placeholders with
distinct local passwords. Start PostgreSQL from the repository root:

```sh
docker compose up -d --wait postgres
docker compose ps
```

Connect to `127.0.0.1` on port `5432`. Set `BOOKFLOW_POSTGRES_PORT` in `.env`
to use a different host port.

| Service | Database | Login role |
| --- | --- | --- |
| Organization | `bookflow_organization` | `bookflow_organization` |
| Booking | `bookflow_booking` | `bookflow_booking` |

Each role can connect to its own database. The initialization script applies
the passwords and permissions when the data volume is first created. Use
`docker compose down` to stop the container and keep the data.
`docker compose down --volumes` deletes all local PostgreSQL data. The next
startup creates a fresh volume and runs initialization again.

### Run the services with the local profile

After PostgreSQL is healthy, export the matching password variable from your
`.env` file in each service's terminal or IDE run configuration.
Set `BOOKFLOW_POSTGRES_PORT` there as well if you changed it in Compose.

| Service | Password variable | HTTP port |
| --- | --- | --- |
| Organization | `BOOKFLOW_ORGANIZATION_DB_PASSWORD` | `8080` |
| Booking | `BOOKFLOW_BOOKING_DB_PASSWORD` | `8081` |

Run each command in its own terminal from the repository root:

```sh
mvn -pl services/organization-service "-Dspring-boot.run.profiles=local" spring-boot:run
mvn -pl services/booking-service "-Dspring-boot.run.profiles=local" spring-boot:run
```

Flyway applies each service's versioned SQL migrations to its own database at
startup. The Spring context tests use the `test` profile and run without
PostgreSQL.

### Run the API Gateway

Run the gateway on port `8082` from the repository root.

```sh
mvn -pl services/api-gateway spring-boot:run
```

| Request path | Default upstream | Override variable |
| --- | --- | --- |
| `/api/organizations/**` | `http://127.0.0.1:8080` | `BOOKFLOW_ORGANIZATION_URI` |
| `/api/bookings/**` | `http://127.0.0.1:8081` | `BOOKFLOW_BOOKING_URI` |

The gateway forwards the original path and query string. The gateway routing
tests use local HTTP stubs and run without PostgreSQL or Docker.

## Development Conventions

- Feature branches and pull requests
- Conventional Commits
- Automated testing
- Architecture Decision Records (ADRs)

See [CONTRIBUTING.md](CONTRIBUTING.md) for the development workflow.

## License

MIT
