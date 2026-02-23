# DevConnect
### Journey to connected experience

<p align="left">
  <img alt="Java" src="https://img.shields.io/badge/Java-17-0b3d91?style=for-the-badge">
  <img alt="Spring Boot" src="https://img.shields.io/badge/Spring%20Boot-3.4-2ea44f?style=for-the-badge">
  <img alt="Database" src="https://img.shields.io/badge/DB-H2%20File-1f6feb?style=for-the-badge">
  <img alt="UI" src="https://img.shields.io/badge/UI-Static%20Pages-0f766e?style=for-the-badge">
</p>

Developer portal for API discovery, onboarding, app registration, subscriptions, and credential lifecycle.

## Quick Links
- [What You Get](#what-you-get)
- [Run Locally](#run-locally)
- [Where To Open](#where-to-open)
- [Architecture Snapshot](#architecture-snapshot)
- [Project Structure](#project-structure)
- [System Guide](#system-guide)

## What You Get
| Capability | Description |
|---|---|
| API Catalog | Browse all available APIs from local spec catalog files |
| API Technical Docs | Rich endpoint docs (params, request/response, examples) from YAML/JSON specs |
| Auth | Register, login, forgot-password support |
| Applications | Create/edit consumer apps with lifecycle status |
| Subscription Management | Subscribe/unsubscribe APIs per app |
| Credentials | Generate and rotate credentials per app |
| Profile | View all apps, statuses, subscriptions, and credentials grouped by app |
| Try It | Consumer Swagger experience on `/consumer-docs.html` |

## Run Locally
```bash
mvn spring-boot:run
```

## Where To Open
| Page | URL |
|---|---|
| Home | `http://localhost:8080/` |
| API Catalog | `http://localhost:8080/apis.html` |
| Register / Login | `http://localhost:8080/auth.html` |
| Applications | `http://localhost:8080/applications.html` |
| Profile | `http://localhost:8080/profile.html` |
| Admin | `http://localhost:8080/admin.html` |
| Consumer Swagger | `http://localhost:8080/consumer-docs.html` |

Default admin bootstrap account:
- Email: `admin@cntxt.com`
- Password: `Admin@12345`

## Architecture Snapshot
```mermaid
flowchart LR
  U[Developer] --> UI[Static UI Pages]
  UI --> C1[AuthController]
  UI --> C2[DeveloperPortalController]
  C1 --> S1[AuthService]
  C2 --> S2[DeveloperPortalService]
  S2 --> S3[ApiSpecCatalogService]
  S1 --> DB[(H2 File DB)]
  S2 --> DB
  S3 --> SPEC[/apispecs/*.yaml,json/]
```

## Project Structure
```text
src/main/java/com/portal/devconnect
  controller/      HTTP API layer
  service/         business logic
  persistence/     entities + repositories
  spec/            API spec catalog/parser
  config/          bootstrap/configuration
  exception/       centralized error handling

src/main/resources
  apispecs/        consumer API specs + catalog metadata
  static/          frontend html/js/css
```

## API Surface
- Auth APIs: `/api/auth/*`
- Portal APIs: `/api/portal/*`

## System Guide
Detailed architecture, feature flows, endpoint mapping, and maintainability review:

`docs/DEVCONNECT_SYSTEM_GUIDE.md`
