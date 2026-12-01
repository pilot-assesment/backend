# Flightline catalogue API

Read-only metadata and configuration service for an independent, free pilot aptitude practice platform. Java 21, Spring Boot 3.5.16, Spring Web, Bean Validation, Spring Data JPA, Flyway and MariaDB. Player input, physics, reaction timing and results run exclusively in the browser. There are no accounts, result uploads or score tables.

## Requirements

- Java 21 (`JAVA_HOME` points to the JDK directory).
- Maven is downloaded by the included Maven Wrapper (3.9.11); internet access is needed on the first build.
- MariaDB 11.4 or a compatible later release for running the application and database integration tests.
- Docker is optional for local JVM development and required for the Compose workflow.

The three repositories should remain siblings: `frontend`, `backend`, `database`. The Compose file and full-system startup instructions live in the sibling `database` repository. Flyway SQL lives only in this repository and is packaged into the application JAR.

## Local startup

Create a `flightline` database and a dedicated database user. See `.env.example` for all settings. Spring reads environment variables; it does **not** automatically load a `.env` file. Set variables in your shell or IDE:

```powershell
$env:JAVA_HOME = 'C:\path\to\jdk-21'
$env:DB_URL = 'jdbc:mariadb://localhost:3306/flightline'
$env:DB_USERNAME = 'flightline'
$env:DB_PASSWORD = 'flightline_local'
.\mvnw.cmd spring-boot:run
```

```sh
export JAVA_HOME=/path/to/jdk-21
export DB_URL=jdbc:mariadb://localhost:3306/flightline
export DB_USERNAME=flightline
export DB_PASSWORD=flightline_local
sh mvnw spring-boot:run
```

The default HTTP port is 8080. Check `GET /actuator/health` and `GET /api/v1/stages`. Flyway migrates an empty database and inserts the catalogue before Hibernate validates the schema. Invalid current game configurations prevent application startup and are also validated on reads. Historical configuration versions are retained without applying the current schema validator to retired schemas.

`CORS_ALLOWED_ORIGINS` is a comma-separated allowlist. Defaults allow both `http://localhost:5173` and `http://127.0.0.1:5173`; production deployment should use the actual frontend origin. The API supports GET/HEAD/OPTIONS only and does not use credentials or cookies.

## Tests and build

```powershell
.\mvnw.cmd test       # configuration, service and HTTP tests; no database required
.\mvnw.cmd verify     # also packages the JAR and discovers integration tests
```

On Linux/macOS, use `sh mvnw` instead of `.\mvnw.cmd`. Unit tests test incorrect sequence/duration/version, missing or invalid configuration, HTTP errors, read-only behavior and stage-scoped lookup. Test reports are under `target/surefire-reports`.

Integration tests are explicitly enabled using either of the following methods. **A plain `verify` without either setting skips the database tests; it does not prove database integration.**

With Docker running:

```powershell
$env:RUN_DOCKER_TESTS = 'true'
.\mvnw.cmd verify
```

With an existing **dedicated test database**:

```powershell
$env:TEST_DB_URL = 'jdbc:mariadb://127.0.0.1:3307/flightline_test'
$env:TEST_DB_USERNAME = 'flightline'
$env:TEST_DB_PASSWORD = 'flightline_local'
.\mvnw.cmd verify
```

The nine integration checks cover actual Flyway migrations, idempotent startup, seeded API responses, validated configuration retrieval, not-found behavior and JSON/foreign-key/unique constraints. Tests that temporarily corrupt configuration are transactional and roll back. Do not point tests at production or a shared application database. Reports are under `target/failsafe-reports`; skipped suites are explicitly recorded.

Verified on 2026-11-27 with Java 21.0.11 and the dedicated MariaDB 11.4.14 test database: **53 unit/MVC tests and all 9 external-database integration tests passed**. The run covers six migrations, all 12 assessment configuration/mode endpoints, strict payload validation, database constraints and preservation of historical hand-eye configurations. Nine Docker-backed checks were skipped because this run used the native test database. This does not verify Compose deployment. The managed Flyway version warns that MariaDB 11.4 is newer than its latest tested version (11.2); migration and integration checks nevertheless passed.

Build output: `target/flightline-api-0.1.0.jar`.

```sh
java -jar target/flightline-api-0.1.0.jar
docker build -t flightline-api .
```

The Docker image builds with Maven and Java 21, runs as an unprivileged user and exposes a healthcheck. Supply database credentials as runtime environment variables.

## Structure

```text
src/main/java/com/flightline/
  catalogue/              Controllers, application service and uniform errors
    dto/                  Public response records
    entity/               JPA catalogue entities
    repository/           Stage-scoped database queries
  config/                 Typed game configuration, validation and CORS
src/main/resources/
  db/migration/           Versioned schema and seed migrations
src/test/java/            Unit, HTTP and MariaDB integration tests
```

See [API contract](docs/API.md) and [architecture](docs/ARCHITECTURE.md). Versions and timing invariants are explicitly validated on both sides of the API. To introduce a new configuration, add a new version through a new migration; never edit an applied migration. A client snapshots its chosen configuration before starting a session.

The current hand-eye payload uses schema 2/configuration version 4: control keys apply one `0.65` rad/s angular impulse per distinct press, the ball diameter is 90% of a segment width, and the board can rotate fully while the ball can bounce or detach. V5 omits the deprecated angle limit and supplies `ballRestitution: 0.45`; angular speed remains bounded. Older schema-2 configurations remain readable because the two compatibility fields are optional. Historical migrations and configuration versions 1–3 remain unchanged.

Flyway V6 enables 12 assessment exercises alongside hand-eye, creating 13 available Stage 1 catalogue entries. Their schema-1 assessment payloads specify content ID, question count, total time and phase times. Both backend and frontend validate these fixed rules; generated questions and scoring remain entirely in the browser. Hand-eye display names now use Multitasking and Adaptability; Full Practice contains the three reference modes, with Mixed retained separately. The historical `colorWeights.blue` field weights yellow/Y in the current frontend.

The backend neither calculates nor predicts a candidate's suitability for an airline selection process. This project is independent of airlines and assessment providers.

Flyway V7 enables four Stage 2 exercises: `personality`, `flight-multitasking`, `cognitive-foundation`, and `motivation`. Their strict `stage-two` schema-1 configuration contains `schemaVersion`, `version`, `exerciseType`, `contentId`, `questionCount`, and `totalSeconds`. Counts/timers are 326/0, 20/180, 36/1800, and 36/0 respectively; the flight count describes its two ten-question debriefs and its time describes one flight attempt. Rules and authored questions are browser-side, and no questionnaire responses are stored by the API.

Stage 2 verification on 2026-11-27: 55 unit/MVC tests and 10 native MariaDB integration tests passed, including seven migrations, all four new configuration/mode endpoints and cross-stage isolation. The corresponding ten Docker-backed checks were skipped because the native test database was used. Live Stage 2 endpoints were verified on API 8087 through Vite 5173.

## Stage 3/4 preparation guides

Flyway V8 activates Stage 3 and Stage 4 with updated descriptions. Their editorial content is maintained in the frontend; these stages intentionally return an empty exercise list. No new configuration type or response-storage endpoint is introduced. Verification on 2026-11-27 passed 55 unit/MVC tests and 10 native MariaDB integration tests with all eight migrations applied. The live catalogue was checked through Vite 5173 and API 8087 after restart; all four stages are available.
