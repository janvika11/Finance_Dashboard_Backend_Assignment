# Finance Data Processing and Access Control Backend

**Author:** Janvika Nakka (`janvikankk@gmail.com`)  
**Role:** Backend Developer Intern (Internship assignment)  
**Stack:** Java 21 · Spring Boot · PostgreSQL · Spring Security (JWT) · SpringDoc OpenAPI

This repository implements the backend for a **finance dashboard** scenario: users with roles, financial transactions, aggregated dashboard summaries, and role-based API access. It is structured for clarity (controllers → services → repositories → entities).

---

## Assignment alignment (requirements checklist)

| Requirement | How it is implemented |
|-------------|------------------------|
| **1. User & role management** | `User` entity with `Role` (VIEWER, ANALYST, ADMIN), `active` flag, BCrypt passwords. Register/login via `/api/auth`. Admin APIs under `/api/users` for listing, role updates, activate/deactivate. |
| **2. Financial records** | `Transaction` entity: amount, type (income/expense), category, date, notes, soft-delete flag. CRUD under `/api/transactions` + pagination + `GET /api/transactions/filter` (type, category, date range). |
| **3. Dashboard summaries** | `GET /api/dashboard/summary` returns totals (income, expenses, net), category breakdown, recent activity (via `DashboardService`). |
| **4. Access control** | Spring Security + JWT: `SecurityConfig` rules + `JwtAuthFilter`. VIEWER: read-only transactions; ANALYST/ADMIN: write transactions + dashboard; ADMIN: `/api/users/**`. Method-level security enabled where used. |
| **5. Validation & errors** | Jakarta Validation on DTOs; `GlobalExceptionHandler` for validation and runtime errors with appropriate HTTP status codes. |
| **6. Persistence** | PostgreSQL via Spring Data JPA (`ddl-auto=update` for local dev). |
| **Optional: JWT auth** | Implemented (`JwtService`, Bearer token on protected routes). |
| **Optional: Pagination** | `Pageable` on `GET /api/transactions`. |
| **Optional: Soft delete** | `Transaction.deleted` + service logic avoids hard delete. |
| **Optional: Rate limiting** | `LoginRateLimiter` + `AuthController`: max **3 login attempts per IP per minute**; 4th returns **HTTP 429** with JSON error. |
| **Optional: Tests** | Unit tests for auth, transactions, dashboard services + `DashboardApplicationTests` (context load). |
| **Optional: API docs** | Swagger UI at `/swagger-ui.html`, OpenAPI at `/v3/api-docs`. |

---

## Assumptions & tradeoffs

- **Single JVM:** Login rate limiting is **in-memory** (per IP). Suitable for local dev and assignment demo; for multiple server instances, Redis or similar would be needed.
- **Registration:** Public `POST /api/auth/register` creates users (useful for testing). In production you might restrict who can register.
- **Transactions** are scoped to the **authenticated user** in service layer (users only see their own data unless you extend the model).

---

## Prerequisites

- **JDK 21** (or compatible with Spring Boot parent in `pom.xml`)
- **Maven 3.8+**
- **PostgreSQL** running locally with:
  - Database: `finance_dashboard` (create if missing)
  - Default connection in `application.properties`: `localhost:5432`, user `postgres`, password `postgres` — **adjust as needed**

---

## Configuration

Edit `src/main/resources/application.properties`:

- `spring.datasource.*` — DB URL, username, password  
- `server.port` — default **8081** in this project  

---

## How to run

```bash
cd dashboard
mvn clean install
mvn spring-boot:run
```

Or run `DashboardApplication` from your IDE.

---

## Quick API flow (demo)

1. **Register** `POST http://127.0.0.1:8081/api/auth/register`  
   Body (JSON): `name`, `email`, `password`, `role` (`VIEWER` | `ANALYST` | `ADMIN`).

2. **Login** `POST http://127.0.0.1:8081/api/auth/login`  
   Body: `email`, `password` → returns JWT.

3. **Call protected APIs** with header:  
   `Authorization: Bearer <token>`

4. **Rate limit:** Send **4 logins within 60 seconds** from the same client — the **4th** should return **429** with `"Too many requests. Please try again later."`

**Important:** URL paths must include slashes, e.g. `/api/auth/register` (not `/api/authregister`).

---

## Project layout (high level)

```
src/main/java/com/finance/dashboard/
├── controller/     # REST: Auth, Transaction, Dashboard, User, global exception handling
├── service/        # Business logic
├── repository/     # JPA repositories
├── entity/         # User, Transaction
├── dto/            # Request/response DTOs
├── security/       # JWT, SecurityConfig, LoginRateLimiter, user details
└── enums/          # Role, TransactionType
```

---

## Evaluation criteria (self-map)

| Criterion | Notes |
|-----------|--------|
| Backend design | Layered architecture; clear separation of concerns |
| Logical thinking | Role rules enforced in security config + services |
| Functionality | CRUD, filters, dashboard aggregation, auth |
| Code quality | Lombok DTOs, consistent naming, documented controllers |
| Data modeling | Relational schema with users and transactions |
| Validation & reliability | Bean validation + global handler |
| Documentation | This README, Swagger, inline comments |
| Thoughtfulness | JWT, pagination, soft delete, rate limiting, tests |

---

## Submission

- **Submission deadline:** Mon, 06 Apr 2026, 10:00 pm (per assignment portal)  
- This README is intended to be submitted with the repository link as required by the internship portal.

---

## License / originality

This submission is the author’s own work for assessment purposes.
