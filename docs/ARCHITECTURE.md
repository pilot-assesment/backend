# Backend architecture

The service owns the catalogue, supported configuration versions and schema migrations. It does not own browser game runtime state. The dependency direction is HTTP controller → application service → JPA repositories; DTO records form the public boundary. Repository operations are performed in read-only service transactions, with Open Session in View disabled.

## Database ownership

`stages` → `exercises` → `exercise_modes` form the catalogue. Each exercise belongs to exactly one stage. `(stage_id, slug)` and `(exercise_id, slug)` are unique. Scoped display orders are also unique. Availability is constrained to `available`/`coming-soon`.

`exercise_configurations` belongs exclusively to an exercise. There is no nullable choice between an exercise and a mode owner, no overlapping mode overrides and no implicit inheritance. `(exercise_id, version)` is unique, the JSON must be syntactically valid, and the payload is additionally checked against typed Java records and cross-field rules. Read-time validation protects against direct database changes after startup. Startup validates the newest configuration for each exercise, making invalid currently served configurations fail visibly before the server becomes ready. Historical rows may use retired schemas and are not revalidated against the current schema.

The JSON currently describes the hand-eye configuration schema. Supporting a different game adds its own validated configuration type and chooses it using the exercise type. It must not force new games to implement hand-eye physics. The table structure can remain unchanged. Unknown configuration schemas are rejected until their application support is deployed.

## Releases and configuration

Flyway is the sole schema/seed migration mechanism. Hibernate validates the resulting schema and never creates or updates it. Migration SQL is packaged in the backend JAR. The database repository manages local containers and operational configuration; it does not maintain a second copy of migrations.

Changes use new immutable migration files. A new configuration version is an additional row, not a replacement of a previously used version. The API selects the highest version for an exercise, and the frontend freezes that version before gameplay. Deployment of server changes cannot alter an already running practice.

V1 creates the catalogue schema; V2 seeds the original catalogue and hand-eye schema-1 configuration. V3 adds schema-2/configuration-version-2 with per-press angular impulses and a ball diameter close to one segment width. V4 adds configuration version 3, increasing only `playerImpulse` from `0.32` to `0.65`. V5 adds version 4 for unrestricted board rotation and bouncing/detaching ball physics: it omits the deprecated angle limit and supplies `ballRestitution: 0.45`. Earlier migrations and configuration versions remain unchanged, allowing existing databases to upgrade normally while new databases follow the same five migrations.

Schema-2 compatibility is preserved by making only `maxBoardAngle` and `ballRestitution` optional nullable fields. The retired angle limit remains accepted for old configurations; the browser ignores it. Missing restitution is interpreted as `0.45` by the browser. All other record components are explicitly required during JSON deserialization, including zero-valued settings, and retain strict numeric coercion checks. Serialization omits absent optional fields.

## Public behavior

The REST API supplies catalogue metadata and game configurations with consistent error responses. It has no admin or write endpoints, login, result storage, analytics receiver or user table. CORS uses an explicit origin allowlist. Database credentials are environment variables. Only the health actuator endpoint is exposed.

## Verification

Unit/MVC tests check validation and public HTTP behavior without a database. The same eight integration assertions run against either a Testcontainers MariaDB or an explicitly supplied dedicated MariaDB database. They exercise Flyway, Hibernate validation, real repositories, seeded responses and database constraints. Neither H2 nor mocked repositories are treated as proof of MariaDB compatibility.
