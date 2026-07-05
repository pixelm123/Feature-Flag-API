# Feature Flag API

A small Spring Boot service for managing feature flags across environments, so a team can turn features on or off without redeploying.

## Stack

- Java 17
- Spring Boot 3.2.5 (Web, Data JPA, Validation)
- H2 in-memory database
- springdoc-openapi (Swagger UI)
- Lombok
- JUnit 5 + Mockito + AssertJ

## Running it

```
mvn spring-boot:run
```

The app starts on `http://localhost:8080`.

Swagger UI: `http://localhost:8080/swagger-ui/index.html`
H2 console: `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:featureflagdb`, user `sa`, no password)

## Data model

`FeatureFlag`

| Field | Type |
|---|---|
| id | Long |
| key | String |
| description | String |
| enabled | boolean |
| environment | Environment (`DEV`, `QA`, `STAGING`, `PROD`) |
| createdAt | LocalDateTime |
| updatedAt | LocalDateTime |

A flag's `key` must be lowercase, hyphen-separated, and no more than 50 characters (e.g. `new-checkout`, not `New Checkout`). The same key can exist in more than one environment, but not twice in the same one.

## Endpoints

| Method | Path | Description |
|---|---|---|
| POST | `/api/flags` | Create a flag |
| GET | `/api/flags/{key}` | Get a flag by key (optional `?environment=` to disambiguate) |
| GET | `/api/flags?page=&size=` | List flags, paginated |
| PATCH | `/api/flags/{key}` | Update a flag (e.g. toggle `enabled`) |
| PATCH | `/api/flags/bulk` | Toggle multiple flags at once |
| DELETE | `/api/flags/{key}` | Delete a flag |

Because the same key can live in several environments, `GET`/`PATCH`/`DELETE /api/flags/{key}` accept an optional `environment` query param. If it's omitted, the oldest matching flag is used.

### Examples

Create:

```
POST /api/flags
{
  "key": "new-checkout",
  "description": "Enable new checkout flow",
  "environment": "PROD",
  "enabled": false
}
```

Toggle:

```
PATCH /api/flags/new-checkout
{
  "enabled": true
}
```

Bulk toggle:

```
PATCH /api/flags/bulk
{
  "keys": ["new-checkout", "holiday-banner"],
  "enabled": true
}
```

## Business rules

- Duplicate `key` + `environment` on create → `409 Conflict`
- Unknown flag on get/update/delete → `404 Not Found`
- Invalid `environment` value or malformed `key` → `400 Bad Request`
- Errors are returned as a consistent JSON body: `timestamp`, `status`, `message`, and (for validation failures) a per-field `errors` map.

## Project structure

```
controller   REST endpoints
service      business logic and rules
repository   Spring Data JPA repository
entity       FeatureFlag, Environment
dto          request/response objects (entity is never exposed directly)
mapper       entity <-> DTO conversion
exception    custom exceptions + global exception handler
config       OpenAPI/Swagger config
```

## Tests

```
mvn test
```

Covers flag creation, duplicate-key conflicts, lookups, not-found handling, toggling, bulk toggle, deletion, and pagination.
