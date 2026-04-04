# Finance Dashboard Backend

A production-ready RESTful backend API for a finance dashboard system built with Spring Boot 4.x and PostgreSQL. Supports financial record management, role-based access control, and dashboard analytics.

**Author:** Janvika Nakka · Internship assignment submission

---

## Live deployment

**Base URL:** [https://finance-dashboard-backend-assignment.onrender.com](https://finance-dashboard-backend-assignment.onrender.com)

**Swagger UI:**

- [https://finance-dashboard-backend-assignment.onrender.com/swagger-ui/index.html](https://finance-dashboard-backend-assignment.onrender.com/swagger-ui/index.html)
- If that path 404s, try: [https://finance-dashboard-backend-assignment.onrender.com/swagger-ui.html](https://finance-dashboard-backend-assignment.onrender.com/swagger-ui.html) (SpringDoc default)

**Quick test (Postman):** `POST https://finance-dashboard-backend-assignment.onrender.com/api/auth/register` with JSON body, for example:

```json
{
    "name": "Admin User",
    "email": "admin@finance.com",
    "password": "admin123",
    "role": "ADMIN"
}
```

**Rate limiting (live):** After that user exists, send **login** **4 times in a row** (within ~60 seconds) from Postman:

`POST https://finance-dashboard-backend-assignment.onrender.com/api/auth/login`

```json
{
    "email": "admin@finance.com",
    "password": "admin123"
}
```

- Requests **1–3** should return **200** with a JWT.  
- Request **4** should return **429** with: `"Too many requests. Please try again later."` (per IP per minute).

> **Note:** Free Render web services spin down after idle time; the first request after sleep may take **1–2 minutes** to wake up.

---

## Live Postman checklist (16 steps)

**Base URL:** `https://finance-dashboard-backend-assignment.onrender.com`

**Important:** Registration JSON must use **`name`** (not `fullName`). **`role`** must be all caps: `ADMIN`, `ANALYST`, or `VIEWER`.

| # | Action | Method & path | Notes |
|---|--------|---------------|--------|
| 1 | Register 3 users | `POST /api/auth/register` | Bodies below — register ADMIN, ANALYST, VIEWER |
| 2 | Login, save tokens | `POST /api/auth/login` | Save `token` from each user you need |
| 3 | Create 4 transactions | `POST /api/transactions` | `Authorization: Bearer <admin_token>` — bodies below, one at a time |
| 4 | List transactions (paged) | `GET /api/transactions?page=0&size=10` | Bearer admin |
| 5 | Filter by type | `GET /api/transactions/filter?type=INCOME` | Bearer admin |
| 6 | Filter by category | `GET /api/transactions/filter?category=Food` | Bearer admin |
| 7 | Filter by date range | `GET /api/transactions/filter?startDate=2024-04-01&endDate=2024-04-05` | Bearer admin |
| 8 | Get one transaction | `GET /api/transactions/{id}` | Use real `id` from step 3 (e.g. `1` if first created) |
| 9 | Update transaction | `PUT /api/transactions/{id}` | Bearer admin — body below |
| 10 | Dashboard summary | `GET /api/dashboard/summary` | Bearer **ANALYST** or **ADMIN** (not VIEWER) |
| 11 | List all users | `GET /api/users` | Bearer **ADMIN** only |
| 12 | Change user role | `PUT /api/users/{id}/role?role=ANALYST` | Replace `{id}` with real user id from step 11 |
| 13 | Deactivate user | `PUT /api/users/{id}/status?active=false` | Bearer ADMIN |
| 14 | VIEWER must not create tx | `POST /api/transactions` | Bearer **viewer_token** — expect **403** |
| 15 | Soft delete transaction | `DELETE /api/transactions/{id}` | Bearer admin |
| 16 | Rate limit login | `POST /api/auth/login` ×4 rapid | Same body as step 2 — **4th → 429** |

**1 — Register ADMIN:**

```json
POST /api/auth/register
{
    "name": "Admin User",
    "email": "admin@finance.com",
    "password": "admin123",
    "role": "ADMIN"
}
```

**1 — Register ANALYST:**

```json
{
    "name": "Analyst User",
    "email": "analyst@finance.com",
    "password": "analyst123",
    "role": "ANALYST"
}
```

**1 — Register VIEWER:**

```json
{
    "name": "Viewer User",
    "email": "viewer@finance.com",
    "password": "viewer123",
    "role": "VIEWER"
}
```

**2 — Login (example admin):**

```json
POST /api/auth/login
{
    "email": "admin@finance.com",
    "password": "admin123"
}
```

**3 — Transactions (send one at a time with `Authorization: Bearer <admin_token>`):**

```json
{"amount": 50000, "type": "INCOME", "category": "Salary", "date": "2024-04-01", "notes": "Monthly salary"}
```

```json
{"amount": 10000, "type": "INCOME", "category": "Freelance", "date": "2024-04-05", "notes": "Web project"}
```

```json
{"amount": 5000, "type": "EXPENSE", "category": "Food", "date": "2024-04-02", "notes": "Groceries"}
```

```json
{"amount": 15000, "type": "EXPENSE", "category": "Rent", "date": "2024-04-03", "notes": "Monthly rent"}
```

**9 — Update transaction (replace `{id}`):**

```json
{"amount": 55000, "type": "INCOME", "category": "Salary", "date": "2024-04-01", "notes": "Updated salary"}
```

**14 — VIEWER create attempt (expect 403):**

```json
{"amount": 1000, "type": "INCOME", "category": "Test", "date": "2024-04-01"}
```

**16 — Rate limit:** `POST /api/auth/login` with admin email/password **four times quickly**; response #4:

```json
{
    "error": "Too many requests. Please try again later.",
    "status": 429
}
```

---

## Tech Stack

| Technology | Version | Purpose |
|------------|---------|---------|
| Java | 21 (`pom.xml`; JDK 21+ / 22 OK) | Primary language |
| Spring Boot | 4.0.5 | Backend framework |
| PostgreSQL | 17 | Relational database |
| Spring Security + JWT | Latest | Authentication and authorization |
| Spring Data JPA + Hibernate | Latest | ORM for database operations |
| Lombok | Latest | Reduces boilerplate code |
| SpringDoc OpenAPI | 2.8.6 | Swagger API documentation |
| JUnit 5 + Mockito | Latest | Unit testing |
| Maven | Latest | Dependency management |

---

## Project Structure

```
src/main/java/com/finance/dashboard/
├── controller/
│   ├── AuthController.java
│   ├── TransactionController.java
│   ├── UserController.java
│   ├── DashboardController.java
│   └── GlobalExceptionHandler.java
├── service/
│   ├── AuthService.java
│   ├── TransactionService.java
│   ├── UserService.java
│   └── DashboardService.java
├── service/impl/
│   ├── AuthServiceImpl.java
│   ├── TransactionServiceImpl.java
│   ├── UserServiceImpl.java
│   └── DashboardServiceImpl.java
├── repository/
│   ├── UserRepository.java
│   └── TransactionRepository.java
├── entity/
│   ├── User.java
│   └── Transaction.java
├── dto/
│   ├── RegisterRequest.java
│   ├── LoginRequest.java
│   ├── AuthResponse.java
│   ├── TransactionRequest.java
│   ├── TransactionResponse.java
│   ├── UserResponse.java
│   └── DashboardSummaryResponse.java
├── security/
│   ├── JwtService.java
│   ├── JwtAuthFilter.java
│   ├── SecurityConfig.java
│   ├── CustomUserDetailsService.java
│   ├── LoginRateLimiter.java
│   └── SwaggerConfig.java
└── enums/
    ├── Role.java
    └── TransactionType.java
```

---

## Local Setup

### Prerequisites

- Java 21+ (JDK 22 works if your toolchain matches)
- PostgreSQL 17
- Maven (or use included Maven Wrapper: `mvnw` / `mvnw.cmd`)

### Steps

**1. Clone the repository:**

```bash
git clone https://github.com/janvika11/Finance_Dashboard_Backend_Assignment.git
cd Finance_Dashboard_Backend_Assignment
```

**2. Create PostgreSQL database:**

```sql
CREATE DATABASE finance_dashboard;
```

**3. Update `src/main/resources/application.properties`:**

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/finance_dashboard
spring.datasource.username=your_username
spring.datasource.password=your_password
server.port=8081
```

**4. Run the application:**

```bash
# Windows
mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

Or: `mvn spring-boot:run` if Maven is installed globally.

**5. Access Swagger UI:**

[http://localhost:8081/swagger-ui/index.html](http://localhost:8081/swagger-ui/index.html)

(OpenAPI JSON: `/v3/api-docs`)

Hibernate automatically creates all database tables on first run (`ddl-auto=update`).

---

## Quick Test Credentials

Register these users to test the system:

**Admin Account:**

```json
POST /api/auth/register
{
    "name": "Admin User",
    "email": "admin@finance.com",
    "password": "admin123",
    "role": "ADMIN"
}
```

**Analyst Account:**

```json
POST /api/auth/register
{
    "name": "Analyst User",
    "email": "analyst@finance.com",
    "password": "analyst123",
    "role": "ANALYST"
}
```

**Viewer Account:**

```json
POST /api/auth/register
{
    "name": "Viewer User",
    "email": "viewer@finance.com",
    "password": "viewer123",
    "role": "VIEWER"
}
```

Then login to get your JWT token:

```json
POST /api/auth/login
{
    "email": "admin@finance.com",
    "password": "admin123"
}
```

Use the token in all subsequent requests:

```http
Authorization: Bearer <your_token>
```

---

## API Endpoints

### Authentication (Public)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login and get JWT token |

**Register example:**

```json
POST /api/auth/register
{
    "name": "John Doe",
    "email": "john@example.com",
    "password": "password123",
    "role": "ANALYST"
}
```

**Login example:**

```json
POST /api/auth/login
{
    "email": "john@example.com",
    "password": "password123"
}
```

**Login response:**

```json
{
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "email": "john@example.com",
    "role": "ANALYST"
}
```

---

### Transactions (Authenticated)

| Method | Endpoint | Role Required | Description |
|--------|----------|---------------|-------------|
| POST | `/api/transactions` | ANALYST, ADMIN | Create transaction |
| GET | `/api/transactions` | VIEWER, ANALYST, ADMIN | Get paginated transactions |
| GET | `/api/transactions/{id}` | VIEWER, ANALYST, ADMIN | Get transaction by ID |
| PUT | `/api/transactions/{id}` | ANALYST, ADMIN | Update transaction |
| DELETE | `/api/transactions/{id}` | ANALYST, ADMIN | Soft delete transaction |
| GET | `/api/transactions/filter` | VIEWER, ANALYST, ADMIN | Filter transactions |

**Create transaction:**

```json
POST /api/transactions
Authorization: Bearer <token>

{
    "amount": 50000.00,
    "type": "INCOME",
    "category": "Salary",
    "date": "2024-04-01",
    "notes": "Monthly salary"
}
```

**Get paginated transactions:**

```http
GET /api/transactions?page=0&size=10
Authorization: Bearer <token>
```

**Filter by type:**

```http
GET /api/transactions/filter?type=INCOME
Authorization: Bearer <token>
```

**Filter by category:**

```http
GET /api/transactions/filter?category=Food
Authorization: Bearer <token>
```

**Filter by date range:**

```http
GET /api/transactions/filter?startDate=2024-04-01&endDate=2024-04-30
Authorization: Bearer <token>
```

**Transaction response:**

```json
{
    "id": 1,
    "amount": 50000.00,
    "type": "INCOME",
    "category": "Salary",
    "date": "2024-04-01",
    "notes": "Monthly salary",
    "createdAt": "2024-04-01T10:30:00",
    "userId": 1
}
```

---

### Dashboard (ANALYST, ADMIN only)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/dashboard/summary` | Get complete financial summary |

```http
GET /api/dashboard/summary
Authorization: Bearer <token>
```

**Dashboard response (shape may vary slightly by implementation):**

```json
{
    "totalIncome": 60000.00,
    "totalExpenses": 20000.00,
    "netBalance": 40000.00,
    "categoryBreakdown": {
        "Salary": 50000.00,
        "Freelance": 10000.00,
        "Food": 5000.00,
        "Rent": 15000.00
    },
    "recentTransactions": []
}
```

---

### User Management (ADMIN only)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/users` | Get all users |
| GET | `/api/users/{id}` | Get user by ID |
| PUT | `/api/users/{id}/role?role=ANALYST` | Update user role |
| PUT | `/api/users/{id}/status?active=false` | Activate or deactivate user |
| DELETE | `/api/users/{id}` | Delete user |

---

## Access Control

| Action | VIEWER | ANALYST | ADMIN |
|--------|--------|---------|-------|
| View transactions (GET) | ✅ | ✅ | ✅ |
| Create transactions | ❌ | ✅ | ✅ |
| Update transactions | ❌ | ✅ | ✅ |
| Delete transactions | ❌ | ✅ | ✅ |
| View dashboard summary | ❌ | ✅ | ✅ |
| Manage users | ❌ | ❌ | ✅ |

Access control is enforced in Spring Security (`SecurityConfig`) — unauthorized requests are rejected before business logic runs.

---

## Error Responses

**Validation error (400):**

```json
{
    "timestamp": "2024-04-01T10:30:00",
    "status": 400,
    "errors": {
        "email": "Email must be valid",
        "name": "Name is required"
    }
}
```

**Access denied (403):**

```json
{
    "timestamp": "2024-04-01T10:30:00",
    "status": 403,
    "error": "Access denied"
}
```

**Rate limit exceeded (429):**

```json
{
    "error": "Too many requests. Please try again later.",
    "status": 429
}
```

**Business / runtime errors (often 400 via handler):**

```json
{
    "timestamp": "2024-04-01T10:30:00",
    "status": 400,
    "error": "Transaction not found"
}
```

---

## Features Implemented

### Core Requirements

- ✅ User management with role assignment and active/inactive status
- ✅ Financial records CRUD with filtering
- ✅ Dashboard summary APIs with totals and category breakdown
- ✅ Role based access control (VIEWER, ANALYST, ADMIN)
- ✅ Input validation with meaningful error messages
- ✅ Global exception handling with appropriate HTTP status codes
- ✅ PostgreSQL data persistence

### Optional Enhancements

- ✅ JWT based stateless authentication
- ✅ Pagination on transaction listing
- ✅ Soft delete for transactions
- ✅ Filter by type, category and date range
- ✅ Swagger/OpenAPI documentation
- ✅ Login rate limiting (3 login requests per minute per IP; 4th returns 429)
- ✅ Unit tests with Mockito (8 test methods)

---

## Design Decisions

**Layered Architecture**  
Controller → Service → Repository. Each layer has one responsibility. Clean, maintainable, testable.

**Interface + Implementation Pattern**  
Service interfaces define contracts. Implementations hold logic. Easy to mock in tests.

**DTOs for All Responses**  
Entities are not exposed directly. Passwords never leave the backend.

**BigDecimal for Financial Amounts**  
Avoids floating-point precision issues for money.

**Soft Delete for Transactions**  
`deleted=true` instead of physical removal where implemented — supports audit-style workflows.

**Stateless JWT Authentication**  
No server-side sessions. Each request can carry `Authorization: Bearer …`.

**Rate Limiting on Login**  
Limits repeated login calls per client IP (in-memory, single-instance friendly).

---

## Assumptions

- Each user manages their own transactions — users cannot access other users’ data
- Notes on transactions are optional where the model allows
- Public registration is enabled for local/testing (`POST /api/auth/register`)
- JWT tokens expire after **24 hours** (`JwtService` `86400000` ms)
- Soft delete applies to transactions where implemented
- Login rate limit window is **60 seconds** per normalized IP (`LoginRateLimiter`)

---

## Running Tests

```bash
mvnw.cmd test
# or
./mvnw test
# or
mvn test
```

Eight tests across:

- Auth service (registration success, duplicate email)
- Transaction service (create, get by id, delete / isolation)
- Dashboard service (summary, empty data)
- Spring context load (`DashboardApplicationTests`)

---

## What I Would Change for Production

- Move JWT secret to environment variables or a secrets manager
- Use Flyway/Liquibase instead of `ddl-auto=update`
- Redis (or similar) for distributed rate limiting across instances
- More integration / API tests
- Audit logging for financial changes
- Refresh tokens
- Docker / CI pipeline for repeatable deploys

---

## Troubleshooting

**403 Forbidden on public endpoints:**  
Use the full path: `/api/auth/register` — not `/api/authregister`.

**401 Unauthorized:**  
Missing or expired JWT. Log in again.

**403 on dashboard:**  
VIEWER cannot call `/api/dashboard/summary`. Use ANALYST or ADMIN.

**403 on create/update/delete transaction:**  
VIEWER is read-only. Use ANALYST or ADMIN.

**Database connection error:**  
Ensure PostgreSQL is running and the DB `finance_dashboard` exists. Example (Windows service name may vary):

```bash
net start postgresql-x64-17
```

**429 on login:**  
More than 3 login requests from the same IP within one minute. Wait up to 60 seconds or test from another network path.

---

**GitHub repository:** [https://github.com/janvika11/Finance_Dashboard_Backend_Assignment](https://github.com/janvika11/Finance_Dashboard_Backend_Assignment)
