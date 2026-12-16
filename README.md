# Findora — Campus Lost & Found

**A Smart Item Recovery System for college campuses: report lost belongings, search found items, get match suggestions, and manage claims through an administrator workflow.**

Findora is a full-stack Java application. The backend is a Spring Boot REST API backed by PostgreSQL (H2 for zero-setup local development); the frontend is a React + TypeScript single-page app. The project also demonstrates four hand-written data structures used inside the service layer.

---

## Features

### Student
- Register and sign in (JWT authentication).
- Report lost or found items with category, location, date and description.
- Browse and search all reports; filter by type, status, category branch and location.
- View confidence-scored match suggestions for a report.
- Submit claim requests against found items and track their status.

### Administrator
- View dashboard statistics (items, claims, users, recoveries).
- Review pending claims in FIFO order and approve or reject them.
- Update item status (active, pending claim, returned, closed, archived).
- Undo the most recent administrative action (command + stack based).
- Browse every item record.

### Item photos
- Report lost or found items with an optional photo taken with the device camera or uploaded from the gallery/computer.
- Preview, remove or replace the photo before submitting a report.
- JPG, JPEG, PNG and WEBP images up to 5 MB are accepted; uploads require authentication.
- Photos are stored under a configurable directory (`findora.storage.location`) and served at `/uploads/{filename}`.
- Item cards, item details and match suggestions show the stored photos side by side for visual comparison.

### Smart matching
The scoring engine compares a lost report with active found reports:

```text
score = 0.30 * nameSimilarity
      + 0.20 * categoryMatch
      + 0.15 * locationMatch
      + 0.15 * dateProximity
      + 0.20 * keywordOverlap
```

`nameSimilarity` and `keywordOverlap` use token Jaccard similarity; category match gives full credit for the same category and partial credit for the same parent category; date proximity decays over a 14-day window. Weights, threshold and top-N are configurable in `application.yml`.

---

## Tech stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Backend framework | Spring Boot 3.5 (Web, Data JPA, Security, Validation, Actuator) |
| Authentication | Spring Security 6 + JWT (jjwt), BCrypt password hashing |
| Database | PostgreSQL 17 (production) / H2 in PostgreSQL mode (local default) |
| Migrations | Flyway (`V1__init.sql`, `V2__seed_categories.sql`) |
| API docs | springdoc-openapi (Swagger UI) |
| Build | Maven (wrapper included) |
| Frontend | React 19 + TypeScript 5 + Vite 6 |
| Routing / server state | React Router 7, TanStack Query 5 |
| Styling / forms | Tailwind CSS 4, React Hook Form + Zod |
| HTTP client | Axios with JWT interceptors |
| Testing | JUnit 5, MockMvc, AssertJ, Testcontainers (available) |
| Deployment | Docker Compose, Nginx, PostgreSQL |

---

## Architecture

```text
┌─────────────────────────────────────────────────────────────┐
│ React SPA (Vite)                                            │
│  Login / Register · Browse & filter · Report · Claims       │
│  Admin dashboard · Claim decisions · Undo                   │
└───────────────────────────┬─────────────────────────────────┘
                            │ JSON over HTTP (JWT bearer)
┌───────────────────────────▼─────────────────────────────────┐
│ Spring Boot REST API                                        │
│  controller → service → repository → database               │
│  Spring Security filter chain · Bean validation             │
└───────────┬─────────────────────────────────┬───────────────┘
            │                                 │
┌───────────▼───────────────┐     ┌───────────▼───────────────┐
│ Service layer             │     │ Persistence               │
│ AuthService, ItemService, │     │ Spring Data JPA           │
│ MatchingService,          │     │ repositories + entities   │
│ ClaimService, AdminService│     │ Flyway migrations         │
│ UndoService               │     │ PostgreSQL / H2           │
│                           │     │                           │
│ Manual data structures:   │     │                           │
│ Stack · Queue ·           │     │                           │
│ SinglyLinkedList · Tree   │     │                           │
└───────────────────────────┘     └───────────────────────────┘
```

The database is always the source of truth. The manual data structures are in-memory working structures that are rebuilt from the database, never a replacement for it.

---

## Data structures and where they are used

| Structure | Location | Purpose |
|---|---|---|
| `Stack<T>` | `UndoService` | LIFO undo history for administrative actions; the `undo_log` table keeps a durable audit trail |
| `Queue<T>` | `ClaimService` | FIFO view of pending claim ids, rebuilt from the database on every admin read |
| `SinglyLinkedList<T>` | `ItemService` | Working set used for browse, search and filtering |
| `TreeNode<T>` + `CategoryTree` | `CategoryService` | Category hierarchy and descendant-aware filtering ("Electronics" also matches "Mobile") |

All four live in `com.findora.datastructure`, are generic where appropriate, and have no dependency on Spring, JPA or the domain entities.

---

## Project structure

```text
Findora/
├── pom.xml                          # Spring Boot backend
├── mvnw / mvnw.cmd                  # Maven wrapper
├── src/main/java/com/findora/
│   ├── config/                      # Security, CORS, OpenAPI, data seeding
│   ├── controller/                  # REST endpoints
│   ├── datastructure/               # Manual Stack, Queue, LinkedList, Tree
│   ├── domain/entity/               # JPA entities
│   ├── domain/enums/                # Roles, item/claim statuses
│   ├── domain/model/                # Framework-free Category used by CategoryTree
│   ├── dto/                         # Request/response records + mappers
│   ├── exception/                   # API exceptions and error handler
│   ├── matching/                    # Strategy pattern scoring engine
│   ├── repository/                  # Spring Data JPA repositories
│   ├── security/                    # JWT service, filter, UserDetailsService
│   └── service/                     # Business logic + undo commands
├── src/main/resources/
│   ├── application.yml              # H2 default profile
│   ├── application-postgres.yml     # Production profile
│   └── db/migration/                # Flyway SQL migrations
├── src/test/java/                   # Unit + integration tests
├── frontend/
│   ├── src/api/                     # Axios client and shared types
│   ├── src/auth/                    # Auth context
│   ├── src/components/              # Layout, route guard, status badge
│   ├── src/pages/                   # Login, register, browse, report, claims, admin
│   └── nginx.conf                   # SPA fallback + API proxy
├── Dockerfile                       # Backend image
├── docker-compose.yml               # PostgreSQL + backend + frontend
└── .env.example
```

---

## Getting started

### Prerequisites
- Java 21 (JDK)
- Node.js 20+ and npm
- Maven 3.9+ — or use the included wrapper (`./mvnw`, `mvnw.cmd`)
- Docker (optional, for PostgreSQL)

### Option A — Local development (H2 database)

Start the API:

```powershell
.\mvnw.cmd spring-boot:run
```

The API runs at `http://localhost:8080` and uses a file database in `./data/findora` (created automatically). Flyway creates the schema and seeds categories on first launch. A default administrator is seeded from configuration.

Start the React app in a second terminal:

```powershell
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`. Vite proxies `/api` to the backend.

Default administrator: **admin / Admin@123** (change it immediately outside local development).

### Demo data (local development)

The local database in `./data/` is seeded with sample records so you can try search and matching straight away:

| Account | Password | Role |
|---|---|---|
| `admin` | `Admin@123` | Administrator |
| `student` | `Student@123` | Student (Demo Student) |

Four sample items are present (2 found + 2 lost), arranged as two lost/found pairs:

| Type | Title | Category | Location |
|---|---|---|---|
| FOUND | Black iPhone 14 with blue silicone case | Mobile | Central Library |
| LOST | iPhone 14 (black) with blue case | Mobile | Central Library |
| FOUND | Brown leather wallet with student ID | Wallet | Main Cafeteria |
| LOST | Brown leather wallet | Wallet | Main Cafeteria |

These are development records only. Deleting `data/` and restarting recreates the schema, categories and administrator, but not the sample items.

### Option B — Docker Compose (PostgreSQL)

```powershell
Copy-Item .env.example .env    # then edit the secrets
docker compose up --build
```

- Frontend: `http://localhost:5173`
- API: `http://localhost:8080`
- PostgreSQL: `localhost:5432` (data persisted in the `findora-db` volume)

### Useful URLs

| URL | Purpose |
|---|---|
| `http://localhost:8080/swagger-ui.html` | Interactive API documentation |
| `http://localhost:8080/actuator/health` | Health check |
| `http://localhost:8080/h2-console` | H2 console (local profile only) |

H2 console connection: JDBC URL `jdbc:h2:file:./data/findora`, user `sa`, empty password.

---

## API overview

All endpoints are under `/api` except Actuator and Swagger. Protected endpoints require `Authorization: Bearer <token>`.

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | `/auth/register` | Public | Register a student and receive a token |
| POST | `/auth/login` | Public | Authenticate and receive a token |
| GET | `/auth/me` | Any user | Current profile |
| GET | `/categories` | Authenticated | Flat category list |
| GET | `/categories/tree` | Authenticated | Category hierarchy |
| GET | `/items` | Authenticated | Search/filter (`q`, `type`, `status`, `categoryId`, `location`) |
| POST | `/items` | Authenticated | Report a lost or found item |
| POST | `/items/images` | Authenticated | Upload an item photo (`multipart/form-data`, field `file`) |
| GET | `/items/mine` | Authenticated | Current user's reports |
| GET | `/items/{id}` | Authenticated | Item detail |
| GET | `/items/{id}/matches` | Authenticated | Top match suggestions with score breakdown |
| POST | `/claims` | Student | Submit a claim for a found item |
| GET | `/claims/mine` | Student | Track own claims |
| GET | `/admin/dashboard` | Admin | Dashboard statistics |
| GET | `/admin/claims/pending` | Admin | Pending claims in FIFO order |
| POST | `/admin/claims/{id}/decision` | Admin | Approve or reject a claim |
| GET | `/admin/items` | Admin | All item records |
| PATCH | `/admin/items/{id}/status` | Admin | Change item status |
| POST | `/admin/undo` | Admin | Undo the most recent admin action |
| GET | `/admin/undo/available` | Admin | Number of actions available to undo |

---

## Configuration

Key properties in `src/main/resources/application.yml` (override with environment variables):

| Property | Environment variable | Default |
|---|---|---|
| `findora.jwt.secret` | `FINDORA_JWT_SECRET` | development secret |
| `findora.jwt.expiration-minutes` | `FINDORA_JWT_EXPIRATION_MINUTES` | `120` |
| `findora.cors.allowed-origins` | `FINDORA_CORS_ORIGINS` | `http://localhost:5173` |
| `findora.admin.username` | `FINDORA_ADMIN_USERNAME` | `admin` |
| `findora.admin.password` | `FINDORA_ADMIN_PASSWORD` | `Admin@123` |
| `findora.matching.threshold` | — | `0.5` |
| `findora.matching.top-n` | — | `5` |
| `findora.storage.location` | `FINDORA_STORAGE_LOCATION` | `./data/uploads` |
| `findora.storage.max-file-size` | `FINDORA_MAX_IMAGE_BYTES` | `5242880` (5 MB) |

For PostgreSQL, activate the `postgres` profile and set `JDBC_DATABASE_URL`, `JDBC_DATABASE_USERNAME`, `JDBC_DATABASE_PASSWORD`.

---

## Testing

```powershell
.\mvnw.cmd test
cd frontend; npm run build
```

- `WeightedMatchingEngineTest` — scoring and similarity units.
- `AuthFlowIntegrationTest` — registration, login, profile access and anonymous rejection through MockMvc.
- `ImageUploadIntegrationTest` — upload validation, photo attachment to lost/found items and photo visibility in match suggestions through MockMvc.
- `DataStructureTestRunner` — offline harness for the manual data structures (kept from Phase 2; run its `main` with `javac`/IDE).

Testcontainers dependencies are included so repository tests can be extended to run against a real PostgreSQL instance.

---

## Security

- BCrypt password hashing (never plaintext).
- Stateless JWT authentication with role claims.
- Method-level authorization (`@PreAuthorize`) plus URL-level rules; UI hiding is not treated as security.
- Bean validation on every request DTO.
- Photo uploads require authentication, validate MIME type and magic bytes, use generated filenames and reject unsafe paths.
- JPA parameter binding (no string-built SQL) and Flyway-owned schema.
- CORS restricted to configured origins.
- Secrets supplied through environment variables in deployment.

---

## Roadmap

- [x] Project planning and architecture
- [x] Java project setup and build
- [x] Manual Stack, Queue, Singly Linked List and Category Tree
- [x] PostgreSQL/H2 persistence with Flyway and JPA
- [x] Registration, login and role-based access
- [x] Lost/found reporting, browse, search and filtering
- [x] Weighted smart matching engine
- [x] Claims workflow, admin decisions, undo and dashboard
- [x] React frontend with protected routes and admin panel
- [x] Docker Compose deployment and integration tests
- [ ] Image uploads and image-based matching
- [ ] Email notifications for new matches
- [ ] QR-code item tags
- [ ] Refresh tokens and account management screens

---

## Troubleshooting

**`mvn` is not recognized** — use the wrapper: `.\mvnw.cmd <goal>`.

**Vite build fails with "Application Control policy has blocked this file" on Windows** — the native Rollup binary is being blocked by a machine policy. Run `npm install --no-save @rollup/wasm-node@<same version as rollup>` and replace `node_modules/rollup` with that folder, or build inside Docker. Development (`npm run dev`) is unaffected in most cases.

**Port already in use** — change `server.port` (backend) or the Vite `server.port`, and update the proxy target in `frontend/vite.config.ts`.

**`500` errors mentioning "Name for argument ... not specified"** — Spring cannot infer `@PathVariable` / `@RequestParam` names unless the bytecode keeps parameter names. The build enables the compiler `-parameters` flag (`maven-compiler-plugin` in `pom.xml`), and controller annotations also name their parameters explicitly (for example `@PathVariable("id")`). If you copy controllers into another project, add `<parameters>true</parameters>` to its compiler plugin or write the annotation names explicitly.

**Reset the local database** — stop the API, delete the `data/` directory, and start it again; Flyway recreates and seeds the schema.
