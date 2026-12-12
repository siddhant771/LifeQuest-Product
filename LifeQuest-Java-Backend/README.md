# LifeQuest Java Backend

Spring Boot REST API for the LifeQuest Android client. This project uses Java 21, Spring Boot, Spring Security, JWT, Spring Data JPA, PostgreSQL, Flyway, Maven, JUnit, and Mockito.

## Features

- Registration and login with BCrypt password hashing and signed JWT access tokens.
- User profile and onboarding endpoints.
- Goal, assessment, roadmap, milestone, weekly target, and mission management.
- Recurring missions and future-occurrence cancellation.
- Proof submission/review with duplicate-safe XP awards.
- XP, level, streak, progress summary, achievements, and explainable planning recommendations.
- Database constraints, indexes, and Flyway migrations.
- Ownership checks for user-owned resources.

## Requirements

- Java 21 and Maven 3.9+, or Docker Engine and Docker Compose.

## Run with Docker Compose

1. Copy `.env.example` to `.env`.
2. Set a unique database password, a base64 encoded JWT key with at least 32 decoded random bytes, and a separate random `LIFEQUEST_REVIEW_KEY`.
3. Run `docker compose up --build -d`.
4. Check `http://localhost:8080/actuator/health`.

The API binds to localhost by default. PostgreSQL data uses a named volume.

## Run tests

Start PostgreSQL 17 and configure `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `LIFEQUEST_JWT_SECRET`, and `LIFEQUEST_REVIEW_KEY`, then run:

```bash
./mvnw --batch-mode test
./mvnw --batch-mode package
```

## Configuration

| Variable | Purpose |
|---|---|
| `DB_URL` | PostgreSQL JDBC URL |
| `DB_USERNAME` | Database username |
| `DB_PASSWORD` | Database password |
| `LIFEQUEST_JWT_SECRET` | Base64 secret, at least 32 decoded bytes |
| `LIFEQUEST_REVIEW_KEY` | Separate credential for internal proof review |

Never commit real environment files or production secrets.

## API documentation

- [Authentication](docs/AUTHENTICATION.md)
- [Roadmap generation](docs/ROADMAP_GENERATION.md)
- [Proof and progress](docs/PROOF_AND_PROGRESS_API.md)
- [Full product acceptance scope](docs/FULL_PRODUCT_SCOPE.md)
