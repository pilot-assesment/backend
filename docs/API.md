# Catalogue API v1

All public catalogue endpoints return JSON and are read-only. Arrays are returned directly and sorted by `displayOrder`. No session or authentication is required. Route identifiers accept lowercase letters, digits and single separating hyphens. Stage slugs are currently `1`, `2`, `3`, `4`; exercise slugs are unique **within** a stage.

| GET path | Response |
| --- | --- |
| `/api/v1/stages` | `Stage[]` |
| `/api/v1/stages/{stageSlug}` | `Stage` |
| `/api/v1/stages/{stageSlug}/exercises` | `Exercise[]` |
| `/api/v1/stages/{stageSlug}/exercises/{exerciseSlug}` | `Exercise` |
| `/api/v1/stages/{stageSlug}/exercises/{exerciseSlug}/modes` | `Mode[]` |
| `/api/v1/stages/{stageSlug}/exercises/{exerciseSlug}/config` | `HandEyeConfiguration` or `AssessmentConfiguration` |
| `/actuator/health` | Service and database health (`UP`/`DOWN`) |

`Stage` contains `slug`, `title`, `description`, `displayOrder`, `status`.

`Exercise` contains those fields plus `exerciseType`.

`Mode` contains those fields plus `modeType`.

Status values are `available` and `coming-soon`. Coming-soon exercises are visible as metadata, have no playable configuration and cannot start. An unknown stage returns 404 rather than an empty exercise array. An existing stage with no exercises returns an empty array. Database identifiers and entity relationships are never exposed.

## Hand-eye configuration

`GET /api/v1/stages/1/exercises/hand-eye/config` returns the configuration object directly, without a data envelope:

```json
{
  "schemaVersion": 2,
  "version": 4,
  "segmentCount": 7,
  "segmentDuration": 30,
  "targetSequence": [3, 2, 4, 1, 5, 0, 6],
  "physics": {
    "fixedStepHz": 120, "boardLength": 14, "ballRadius": 0.9,
    "gravity": 9.81, "rollingFactor": 0.7142857143,
    "ballFriction": 0.22, "boardDamping": 2, "playerImpulse": 0.65,
    "ballTorqueInfluence": 0.9,
    "maxAngularVelocity": 1.2, "dropHeight": 2.2,
    "ballRestitution": 0.45
  },
  "concentration": {
    "defaultDifficulty": 6,
    "slow": { "intervalMin": 4, "intervalMax": 6, "visibleFor": 2.2, "responseLimit": 2.2 },
    "fast": { "intervalMin": 0.8, "intervalMax": 1.5, "visibleFor": 0.65, "responseLimit": 0.65 },
    "leftProbability": 0.5,
    "colorWeights": { "red": 1, "green": 1, "blue": 1 }
  }
}
```

All time values above are seconds, angular values are radians and angular speed is radians per second. `playerImpulse` is the angular-velocity increment in radians per second applied once per distinct control-key press; holding a key or keyboard auto-repeat does not apply further impulses. The frontend owns key bindings and exchanges the directions in reversed modes. Physics positions use board-local simulation units; they do not depend on canvas pixels. The ball diameter is 1.8 units, 90% of one 2-unit segment. Validation permits a diameter up to 110% of a segment width. The difficulty slider selects an integer 1–10 and interpolates both interval and visibility endpoints; the backend's shared physics remains the same in all four modes.

The board can rotate through complete revolutions. `maxAngularVelocity` still bounds angular speed, while the old `maxBoardAngle` field is optional and deprecated: older schema-2 payloads may contain it, but the current browser simulation ignores it. `ballRestitution` is an optional dimensionless collision coefficient from 0 to 1 that controls the ball's bounce; the current payload supplies `0.45`. The frontend uses `0.45` when this field is absent in an older payload. Absent optional fields are omitted from serialized API JSON rather than emitted as `null`.

The latest configuration version for the exercise is returned. The payload version must match the database record version. `schemaVersion` identifies the supported payload structure. Unknown fields, missing required fields, out-of-range values, invalid cross-field relationships and changes to the seven-target/30-second invariants are rejected. Numeric strings, booleans in numeric fields, fractional integer fields and trailing JSON tokens are rejected rather than coerced. Frontends must validate the response and hold an immutable snapshot for the entire practice, including Full Practice mode transitions.

Schema 2 replaces schema 1's continuous `playerTorque` setting with `playerImpulse`. Migration V3 inserts configuration version 2 while preserving version 1 unchanged. Migration V4 inserts version 3 with a stronger `0.65` impulse. V5 inserts version 4 with `ballRestitution: 0.45` and no angle limit. Schema 2 remains backward compatible through the optional physics fields. Startup validates only the newest configuration for each exercise; historical rows are retained and are never served as the current configuration. The HTTP route remains `/api/v1` because its catalogue envelope and resource structure are unchanged; clients identify game-payload compatibility through `schemaVersion`.

## Assessment configuration

The 12 additional Stage 1 exercises use exerciseType "assessment", schema version 1 and configuration version 1. For example, GET /api/v1/stages/1/exercises/visual-perception/config returns:

```json
{
  "schemaVersion": 1,
  "version": 1,
  "exerciseType": "assessment",
  "contentId": "visual-perception",
  "questionCount": 30,
  "totalSeconds": 900,
  "prepareSeconds": 4,
  "exposureSeconds": 5,
  "answerSeconds": 0,
  "readingSeconds": 0
}
```

All durations are seconds; zero disables that phase deadline. A total of zero is used for comprehension, which instead has five separate 90-second reading and 30-second answering phases. Content IDs must match the requested exercise slug. Unknown fields, missing fields, coerced numeric types, unsupported schema versions and changed fixed rules are rejected. V6 adds these configurations without modifying historical migrations. Question content, randomization, speech, session state and scoring run locally in the browser.

For hand-eye schema compatibility, concentration.colorWeights.blue retains its historical field name but weights the yellow/Y stimulus in the current client.

## Errors

```json
{
  "status": 404,
  "code": "NOT_FOUND",
  "message": "Exercise not found in this stage.",
  "path": "/api/v1/stages/2/exercises/hand-eye",
  "timestamp": "2026-11-16T11:00:00Z"
}
```

| HTTP | Code | Meaning |
| --- | --- | --- |
| 400 | `INVALID_IDENTIFIER` | Malformed route identifier |
| 404 | `NOT_FOUND` | Missing resource, unavailable exercise or missing configuration |
| 405 | `METHOD_NOT_ALLOWED` | Attempted write or unsupported method |
| 500 | `INVALID_CONFIGURATION` | Stored configuration fails validation |
| 500 | `INTERNAL_ERROR` | Unexpected service/database failure |

405 responses include an `Allow` header identifying supported methods for the requested resource. Internal exception details are logged on the server and are not included in API responses. Backend failure before a session must be handled as a load error by the frontend; backend failure after starting has no impact on the client-side simulation. There is no results ingestion endpoint.
