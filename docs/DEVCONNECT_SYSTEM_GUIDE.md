# DevConnect System Guide
### Journey to connected experience

Comprehensive reference for architecture, feature behavior, control flow, and maintainability priorities.

## Table of Contents
1. [Product Summary](#1-product-summary)
2. [Runtime Architecture](#2-runtime-architecture)
3. [Persistence Model](#3-persistence-model)
4. [Feature Inventory](#4-feature-inventory)
5. [End-to-End Flows](#5-end-to-end-flows)
6. [Maintainability Review](#6-maintainability-review)
7. [Refactor Roadmap](#7-refactor-roadmap)

## 1) Product Summary
DevConnect enables developers to:
- Browse API catalog and technical docs from OpenAPI/Swagger specs.
- Register, login, and recover access through forgot-password flow.
- Create and manage consumer applications.
- Subscribe/unsubscribe APIs per application.
- View and rotate application credentials.
- Use consumer Swagger "Try It" experience from the portal.

### Delivery Model
| Layer | Location | Responsibility |
|---|---|---|
| Backend | `src/main/java/com/portal/devconnect` | APIs, auth, domain logic, persistence |
| Frontend | `src/main/resources/static` | Developer portal pages, navigation, UX |
| API Specs | `src/main/resources/apispecs` | Source of consumer API documentation |
| Database | `./data/developer-portal-db` | Persistent local H2 file storage |

## 2) Runtime Architecture
### 2.1 Logical Components
| Component | Main Files | Responsibility |
|---|---|---|
| Auth API | `controller/AuthController.java` | Register/login/forgot-password endpoints |
| Portal API | `controller/DeveloperPortalController.java` | APIs, apps, subscriptions, profile endpoints |
| Auth Logic | `service/AuthService.java` | Account creation, token issue/lookup |
| Portal Logic | `service/DeveloperPortalService.java` | App lifecycle, subscriptions, credentials, profile aggregation |
| Spec Parsing | `spec/ApiSpecCatalogService.java` | Reads catalog/specs and builds doc-friendly payload |
| Error Handling | `exception/GlobalExceptionHandler.java` | Uniform API error responses |
| DB Bootstrap | `config/DatabaseBootstrapConfig.java` | Lightweight schema bootstrapping/migration support |

### 2.2 UI Surfaces
| Page | Primary Script | Purpose |
|---|---|---|
| `index.html` | `portal-common.js` | Home page overview and journey |
| `apis.html` | `dashboard.js` | API catalog |
| `auth.html` | `auth.js` | Register/login/forgot-password |
| `api-details.html` | `api-details.js` | API detail + subscription entry point |
| `applications.html` | `applications.js` | App cards, credentials, subscription management |
| `profile.html` | `profile.js` | Consolidated account/app/subscription view |
| `consumer-docs.html` | Swagger UI scripts | Consumer Try-It docs |
| Shared nav/auth | `portal-common.js` | Token store, auth state, nav visibility |

### 2.3 Request Flow (High Level)
```mermaid
sequenceDiagram
  participant U as User
  participant UI as Static UI
  participant C as Controller
  participant S as Service
  participant DB as H2 DB
  participant SP as API Spec Files

  U->>UI: Action (browse/login/app/subscription)
  UI->>C: HTTP request
  C->>S: Validate + execute business logic
  S->>DB: Read/write persistent data
  S->>SP: Read API spec metadata (when needed)
  DB-->>S: Data
  SP-->>S: Spec content
  S-->>C: Response DTO
  C-->>UI: JSON response
  UI-->>U: Rendered state
```

## 3) Persistence Model
### 3.1 Entity Tables
| Table | Purpose | Important Columns |
|---|---|---|
| `developer_accounts` | Developer identity | `id`, `full_name`, `email`, `password_hash`, `company`, `use_case`, `created_at` |
| `auth_tokens` | Login bearer tokens | `token`, `account_id`, `issued_at` |
| `consumer_apps` | User-owned apps | `app_id`, `developer_id`, `app_name`, `app_description`, `status`, `created_at`, `client_id`, `client_secret`, `api_key` |
| `api_subscriptions` | App-to-API subscriptions | `id`, `developer_id`, `app_id`, `api_id`, `status`, `subscribed_at` |

### 3.2 Relationship Rules
- One developer can own many applications.
- One application can subscribe to many APIs.
- Duplicate subscription per app/API is blocked by unique constraint (`app_id`, `api_id`).
- Credentials are scoped to application, not individual API subscription.

## 4) Feature Inventory
### 4.1 Auth APIs
| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/auth/register` | Create account and issue token |
| `POST` | `/api/auth/login` | Authenticate and issue token |
| `POST` | `/api/auth/forgot-password` | Password reset helper flow |

### 4.2 Portal APIs
| Area | Method | Endpoint | Purpose |
|---|---|---|---|
| Catalog | `GET` | `/api/portal/apis` | List all APIs |
| API Details | `GET` | `/api/portal/apis/{apiId}` | Load full business + technical API details |
| Applications | `GET` | `/api/portal/apps` | List logged-in user's apps |
| Applications | `POST` | `/api/portal/apps` | Register new app |
| Applications | `PUT` | `/api/portal/apps/{appId}` | Edit app details |
| Credentials | `POST` | `/api/portal/apps/{appId}/credentials/regenerate` | Rotate app credentials |
| Subscription | `POST` | `/api/portal/subscriptions` | Subscribe selected app to API |
| Subscription | `DELETE` | `/api/portal/apps/{appId}/subscriptions/{apiId}` | Remove API subscription |
| Profile | `GET` | `/api/portal/profile` | Consolidated profile/app/subscription response |

### 4.3 Consumer Docs
- URL: `/consumer-docs.html`
- Spec source: `/apispecs/catalog.json` with associated YAML/JSON spec files.

## 5) End-to-End Flows
### A) Public API Exploration (No Login)
1. User opens `index.html` and navigates to API catalog.
2. `dashboard.js` fetches `GET /api/portal/apis`.
3. User navigates to API details and consumer docs.
4. Protected actions (apps/profile/subscription) remain hidden.

### B) Register / Login
1. User submits auth form in `auth.html`.
2. Backend validates and returns `AuthResponse`.
3. Token is stored in browser storage via `portal-common.js`.
4. Navigation state updates to authenticated view.

### C) Application Registration
1. User creates app from `applications.html`.
2. `POST /api/portal/apps` is called.
3. Service validates ownership + uniqueness and persists app.
4. App card appears with status and credentials.

### D) Subscribe API Through App
1. User opens API details page and selects an existing app.
2. `POST /api/portal/subscriptions` creates association.
3. Duplicate checks and ownership checks are enforced.
4. Applications/profile reflect new subscription.

### E) Remove Subscription
1. User opens remove action from app subscription list.
2. Confirmation modal appears.
3. `DELETE /api/portal/apps/{appId}/subscriptions/{apiId}` is invoked.
4. UI reloads current app and profile state.

### F) Regenerate Credentials
1. User chooses regenerate on app card.
2. Confirmation modal appears.
3. `POST /api/portal/apps/{appId}/credentials/regenerate` rotates keys.
4. Updated credentials are shown under that app.

### G) Profile Snapshot
1. `profile.js` loads profile + API catalog metadata.
2. UI groups subscriptions under each user-owned app.
3. App status and mapped API names are displayed consistently.

## 6) Maintainability Review
### 6.1 High Priority
| Priority | Improvement | Why it matters | Affected Area |
|---|---|---|---|
| High | Adopt Spring Security + JWT | Improves token lifecycle, expiry, revocation | `service/AuthService.java`, controllers |
| High | Add structured server logging in exception pipeline | Speeds root-cause analysis for production errors | `exception/GlobalExceptionHandler.java` |
| High | Introduce Flyway/Liquibase | Versioned, repeatable DB schema changes | `config/DatabaseBootstrapConfig.java` |

### 6.2 Medium Priority
| Priority | Improvement | Why it matters | Affected Area |
|---|---|---|---|
| Medium | Remove/merge duplicated domain models | Reduces confusion and maintenance overhead | `model/*`, service DTO boundaries |
| Medium | Split `DeveloperPortalService` | Better testability and clearer ownership | service package |
| Medium | Add integration tests for key journeys | Prevents regressions in core business flows | `src/test` |

### 6.3 Low Priority
| Priority | Improvement | Why it matters | Affected Area |
|---|---|---|---|
| Low | Reusable UI components/partials | Prevents nav/card/modal drift | static pages/scripts |
| Low | Replace status string literals with enums/constants | Improves consistency and safety | service/persistence layers |
| Low | Keep docs synchronized with release changes | Prevents onboarding confusion | `README.md`, this guide |

## 7) Refactor Roadmap
1. Add Flyway baseline and migration scripts.
2. Add security layer with JWT and endpoint authorization.
3. Decompose portal service by bounded responsibilities.
4. Add integration tests for register/login/app/subscription/rotate flows.
5. Establish a release checklist to keep docs and UI behavior synchronized.
