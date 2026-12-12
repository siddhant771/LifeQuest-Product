# LifeQuest Backend

Spring Boot REST API for the LifeQuest Android app. The backend uses Java 21, Spring Boot, PostgreSQL, Flyway, Spring Security, and signed JWT access tokens.

## Features

- Account registration and login with BCrypt password hashing.
- JWT-protected profile and onboarding endpoints.
- Goal, roadmap, milestone, weekly target, and assessment management.
- Daily and recurring missions, including future-series cancellation.
- Proof submission and review with verified XP awards.
- Progress summaries and achievement tracking.
- Explainable, read-only planning recommendations for overdue missions and weekly workload.
- PostgreSQL schema migrations managed by Flyway.
- Ownership checks on user-owned resources.

## Requirements

- Java 21 and Maven 3.9+ for local development.
- Docker Engine and Docker Compose for the containerized stack.

## Run locally with Docker Compose

1. Copy the example environment file:

   ```bash
   cp .env.example .env
   ```

2. Generate a JWT secret with at least 32 random bytes:

   ```bash
   openssl rand -base64 32
   ```

   Put the generated value in `LIFEQUEST_JWT_SECRET`. Set a separate long random value for `LIFEQUEST_REVIEW_KEY`; never reuse the JWT secret.

3. Start PostgreSQL and the API:

   ```bash
   docker compose up --build -d
   ```

4. Check the API health endpoint:

   ```bash
   curl http://localhost:8080/actuator/health
   ```

The API listens on port 8080. PostgreSQL data is stored in the named `postgres_data` volume.

## Run tests without Docker Compose

Start a PostgreSQL 17 instance and configure:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `LIFEQUEST_JWT_SECRET`

Then run:

```bash
mvn --batch-mode test
mvn --batch-mode package
```

Flyway applies database migrations at application startup. Hibernate validates the schema rather than creating or modifying tables.

## Environment variables

| Variable | Purpose |
|---|---|
| `DB_URL` | JDBC URL for PostgreSQL |
| `DB_USERNAME` | PostgreSQL username |
| `DB_PASSWORD` | PostgreSQL password |
| `LIFEQUEST_JWT_SECRET` | Base64-encoded secret; at least 32 decoded bytes |
| `LIFEQUEST_REVIEW_KEY` | Separate secret required by the internal proof-review endpoint |

Do not commit a real `.env` file or production secrets. Configure production values through the deployment platform's secret/environment settings.

## CI

Backend CI runs the Maven test suite, packages the application, and builds the Docker image. Database-backed tests use PostgreSQL 17 as a GitHub Actions service.

