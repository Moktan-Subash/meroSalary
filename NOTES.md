# MeroSalary — Build Log & Practical Notes

> **Companion to `MeroSalary_Learning_Notes.pdf`**
> The PDF covers *theory* (what annotations mean, package structure, etc).
> This file covers the *actual journey* — what we built, errors we hit, decisions we made, and gotchas to remember.
> Plus deeper theory sections to explain the **"why"** behind each piece.

---

## MeroSalary – Feature List

---

# Employee (User)

## Account & Verification

* Signup / Login
* SMS (OTP) verification
* Email verification
* KYC verification (National ID upload)
* Guest mode until KYC approved (3–5 days)

---

## Profile & Employment

* View employer/company
* Job title
* Employment history

---

## Dashboard

* Monthly salary
* Earned salary (current month)
* Available withdrawal amount
* Withdrawal fee shown

---

## Withdraw Salary

* Request withdrawal
* Select amount
* Choose payout method:

  * Bank account
  * eSewa
  * Khalti / IME Pay
* View transaction status (pending / completed / failed)
* Processing time (few hours)

---

## Transactions

* Transaction history
* Withdrawal records
* Fees paid

---

## Notifications

* Withdrawal updates
* KYC status
* Salary updates

---

## Savings Feature

* Monthly saving option
* Add money to savings
* Earn interest
* Withdraw savings anytime

---

## Payment Setup

* Link bank account
* Link digital wallets

---

# Employer

## Employee Management

* Add employees
* Edit employees
* Delete employees

---

## Salary Management

* Set salary
* Set payday
* Update salary details

---

## Dashboard

* Total company salary
* Total withdrawals
* Number of withdrawals
* Employee count

---

## Transactions

* View employee withdrawals
* View total payout amount

---

## Company Setup

* Add company details
* Connect bank account

---

# Admin

## User Management

* Create / Read / Update / Delete employees
* Create / Read / Update / Delete employers

---

## Transaction Control

* View all transactions
* Update transaction status
* Monitor withdrawals

---

## System Control

* Set withdrawal limits
* Set withdrawal fees
* Approve / reject KYC

---

## Analytics

* Total users
* Total withdrawals
* Revenue stats
* Activity logs

---

# DHUKUTI Feature (Future)

* Create dhukuti group
* Join group
* Set:

  * number of members
  * daily contribution
  * duration
* Daily contribution tracking
* Random selection (bingo system)
* Payout lump sum to selected user
* Transfer/priority option:

  * user can sell position for fee
* Transaction tracking

---

# Important Extra Features (Recommended)

* Withdrawal limit control (30–40%)
* Minimum withdrawal amount
* Fraud detection (basic)
* Account freeze option
* Audit logs
* Multi-withdrawal per month
* Support / help section

---

*That's the complete feature list.*

---

## Technical Theory — How It All Works Under the Hood

### 🌐 What is a REST API?

**REST** (Representational State Transfer) is a set of rules for how clients (browsers, apps) talk to servers.

**Core idea:** Each URL represents a *resource* (a thing — a user, a salary record, etc). HTTP methods describe what to *do* with it.

| HTTP Method | Purpose | Example |
|---|---|---|
| **GET** | Read data | `GET /api/users/42` → fetch user 42 |
| **POST** | Create new data | `POST /api/users` → create a user |
| **PUT** | Replace entire resource | `PUT /api/users/42` → replace user 42 |
| **PATCH** | Update part of resource | `PATCH /api/users/42` → update email only |
| **DELETE** | Remove data | `DELETE /api/users/42` → delete user 42 |

**Why REST wins:** Stateless, cacheable, simple, works with any client (browser, mobile, curl). The web is built on it.

---

### 📡 HTTP Status Codes You'll See Daily

| Code | Meaning | When |
|---|---|---|
| `200 OK` | Success | GET worked, data returned |
| `201 Created` | Resource created | POST to create user succeeded |
| `204 No Content` | Success, no body | DELETE succeeded |
| `400 Bad Request` | Client sent garbage | Missing/invalid fields |
| `401 Unauthorized` | Not logged in | No JWT, or invalid JWT |
| `403 Forbidden` | Logged in, but not allowed | Employee trying to access admin route |
| `404 Not Found` | Resource doesn't exist | `GET /api/users/99999` |
| `409 Conflict` | State conflict | Email already exists on register |
| `500 Internal Server Error` | Server crashed | Your code threw an exception |

---

### 🏗️ How Spring Boot Actually Starts

When you click ▶️ on `MeroSalaryApplication`:

1. **`@SpringBootApplication`** fires up three things:
   - `@Configuration` → this class can define beans
   - `@EnableAutoConfiguration` → Spring scans dependencies and auto-configures them (sees JPA → sets up Hibernate; sees Web → starts Tomcat; etc.)
   - `@ComponentScan` → scans your package for `@Component`, `@Service`, `@Repository`, `@RestController` annotations and registers them

2. **IoC Container** (Inversion of Control) boots up:
   - Spring creates ONE instance of each `@Service`, `@Repository`, `@Controller` class
   - These instances are called **beans**
   - Beans are stored in the **ApplicationContext** (a giant map)

3. **Dependency injection** happens:
   - If `UserService` needs `UserRepository`, Spring injects the existing `UserRepository` bean automatically
   - You never write `new UserRepository()` — Spring does it for you

4. **Embedded Tomcat** starts on port 8080 and begins listening for HTTP requests.

**Analogy 🏗️:** Spring is like a building contractor. You hand it blueprints (annotated classes), and it builds + connects everything. You don't build rooms yourself — you just describe them.

---

### 🎯 What is a "Bean"?

A **bean** = any object that Spring manages on your behalf.

```java
@Service
public class UserService { ... }
```

That's a bean. Spring creates it, stores it, and gives it to whoever needs it via `@Autowired`.

**Why beans?**
- **Single instance** (singleton) — efficient, no unnecessary object creation
- **Dependency injection** — beans can depend on other beans without manually wiring them
- **Lifecycle management** — Spring handles init, shutdown, etc.

**Rule of thumb:** If a class has `@Component`, `@Service`, `@Repository`, `@Controller`, or `@RestController` → it's a bean.

---

### 💉 Dependency Injection (DI) — The Key Concept

**Without DI:**
```java
public class UserService {
    private UserRepository repo = new UserRepository(); // tight coupling
}
```

**With DI (Spring way):**
```java
@Service
public class UserService {
    @Autowired
    private UserRepository repo; // Spring injects it
}
```

**Why this matters:**
- **Testing** — you can swap in a mock `UserRepository` for tests
- **Loose coupling** — `UserService` doesn't know *how* `UserRepository` is built
- **Flexibility** — change `UserRepository` implementation without touching `UserService`

**Best practice:** Use **constructor injection** (with Lombok's `@RequiredArgsConstructor`) instead of `@Autowired` on fields. More on this in Session 2.

---

### 🧩 How Annotations Actually Work

Annotations like `@RestController`, `@Entity` are **metadata** — they don't do anything by themselves. Something else has to *read* them and act.

**Two mechanisms:**

1. **Runtime reflection** — Spring scans classes at startup, checks their annotations via Java's reflection API, and acts accordingly. This is how `@RestController`, `@Service` work.

2. **Annotation processing (compile time)** — Lombok's approach. During compilation, an "annotation processor" reads `@Data` and *generates new code* (getters, setters, etc.) before the compiler finishes.

**This is why:**
- Lombok needs **annotation processing enabled** in IntelliJ
- Spring annotations work without any special IDE setup (they run at startup, not compile)

---

### 🗄️ How JPA / Hibernate Works

**JPA** = Java Persistence API (a *spec* — just an interface)
**Hibernate** = the most popular *implementation* of JPA

When you save a User:

```java
userRepository.save(user);
```

Under the hood:
1. Hibernate takes your `User` object
2. Uses its `@Column` annotations to figure out the SQL
3. Generates: `INSERT INTO users (full_name, email, ...) VALUES (?, ?, ...)`
4. Sends the SQL to Postgres via JDBC
5. Returns the saved `User` with generated `id`

**`show-sql=true`** lets you see this SQL in the console. Great for debugging and learning.

**This is called an ORM** — Object-Relational Mapper. Java objects ↔ SQL tables, automatically.

---

### 🔐 Why Spring Security Blocks Everything by Default

**Security philosophy:** Safe by default. If the developer forgets to secure something, it should FAIL safely (locked), not OPEN.

So Spring Security's default: **all endpoints require authentication.**

You have to EXPLICITLY *permit* public endpoints (like login, register, health check) via a `SecurityConfig` class.

**Filter chain concept:** When a request comes in, it passes through a chain of "filters" before reaching your controller:

```
Request → Auth Filter → CORS Filter → CSRF Filter → ... → Controller
```

Each filter can block the request (e.g., "no JWT? reject"). Later, we'll add a custom **JwtFilter** to this chain.

---

### 🔑 Why We Hash Passwords (BCrypt)

**Never store passwords as plain text.** If your DB leaks, every user's password is exposed — and people reuse passwords everywhere.

**Solution:** Hash the password with **BCrypt**:
- Hashing = one-way function. `"mypassword"` → `$2a$10$Xfl0jM...` (gibberish)
- You cannot reverse a hash back to the password
- On login, hash the input and compare to the stored hash
- BCrypt is specifically designed to be **slow** (intentional) — makes brute-force attacks infeasible

**Lesson for Session 2:** Every password stored in our DB will be a BCrypt hash, not the actual password.

---

### 🎟️ Why JWT (for the future)

**Problem with traditional sessions:**
- Server stores session state (who's logged in) in memory or DB
- Doesn't scale across multiple servers (session stickiness problems)

**JWT solution:**
1. User logs in → server creates a **signed token** containing user info (ID, role, expiry)
2. Server sends token to client
3. Client includes token in every request's `Authorization: Bearer <token>` header
4. Server verifies the **signature** (proves token wasn't tampered with) — no DB lookup needed

**JWT structure:** Three parts separated by dots:
```
header.payload.signature
eyJhbGci...  .eyJzdWIi...  .Xfl0jM...
```

**Stateless, scalable, standard.** We'll implement this in Session 2–3.

---

### 🧱 Database Design: Normalization

**Bad design:**
```
users_admin, users_employee, users_employer (3 separate tables)
```
Duplicate fields everywhere. Three login systems. Nightmare to maintain.

**Good design (normalized):**
```
users (common fields: id, email, password, role)
  ↓ user_id (one-to-one)
employees (employee-specific fields)
  ↓ user_id (one-to-one)
employers (employer-specific fields)
```

**Benefits:**
- No duplication
- ONE login endpoint for all user types
- Role stored on `users` table → easy permission checks

This is standard **relational database design**. You'll use this pattern constantly.

---

### 📦 Maven + pom.xml

**Maven** = build tool. It:
1. Downloads dependencies listed in `pom.xml`
2. Compiles your code
3. Runs tests
4. Packages everything into a JAR

**pom.xml = recipe.** Declare what you need, Maven handles the rest.

When you add a new dependency, IntelliJ reloads Maven → downloads the JAR → adds to classpath. You just use it.

**Key commands:**
```bash
./mvnw clean install   # compile, test, package
./mvnw spring-boot:run # run the app
```

---

### 🔄 Request Flow — Golden Rule (from your PDF)

```
Browser → Controller → Service → Repository → Database
                                           ← ← ←
                     Returns DTO (not Entity!) to browser
```

**Why layered architecture:**

| Layer | Responsibility | Why |
|---|---|---|
| **Controller** | Receive HTTP, return HTTP | HTTP is its only concern — no business logic |
| **Service** | Business logic | Calculations, validations, orchestration between repositories |
| **Repository** | DB queries | Only DB — no HTTP, no business logic |
| **Model/Entity** | Data structure | Represents a DB row |
| **DTO** | API input/output shape | Separate from entity — avoids leaking internal fields (like password) |

**Breaking this rule** (e.g., putting DB queries in controllers) makes code impossible to test and maintain. Always respect layers.

---

## Session 1 — Project Setup & Foundations

### What We Did

Created the Spring Boot project via IntelliJ's Spring Initializr. Selected:
- **Java 21**
- **Spring Boot 4.0.5**
- **Maven** (build tool)
- **Group:** `com.merosalary`
- **Artifact:** `meroSalary`

### Dependencies Added to `pom.xml`

| Dependency | Why We Need It |
|---|---|
| `spring-boot-starter-web` | REST APIs, embedded Tomcat, JSON handling |
| `spring-boot-starter-data-jpa` | Database access layer via Hibernate |
| `spring-boot-starter-security` | Authentication & authorization (used later for JWT) |
| `spring-boot-devtools` | Auto-restart on code changes during development |
| `postgresql` (runtime) | JDBC driver — Java's bridge to PostgreSQL |
| `lombok` | Removes boilerplate (getters/setters via `@Data`) |

### Key Files & What They Do

```
meroSalary/
├── pom.xml                              # Dependency list (Maven's recipe)
├── mvnw, mvnw.cmd                       # Run Maven without installing it globally
├── .gitignore                           # Tell Git which files to skip
├── src/main/java/com/merosalary/
│   └── MeroSalaryApplication.java       # Main class — app entry point
├── src/main/resources/
│   └── application.properties           # App config (DB URL, JPA settings)
└── src/test/java/                       # Test code lives here
```

### Why This Structure?

Spring Boot follows a **"convention over configuration"** philosophy. If you put code in the standard layout, it just works — no manual wiring. Break the convention (e.g., put code outside the main package), and Spring won't scan it.

### CLAUDE.md Rules File

Added at project root — tells the AI assistant:
- I'm learning, guide me with hints
- Don't write code unless I explicitly ask
- Explain concepts with analogies
- One task at a time

This file is committed to git so rules persist across sessions.

---

## Session 2 — Package Structure & Layered Architecture

### What We Did

Designed the package layout we'd use for all features going forward:

```
com.merosalary/
├── controller/    → Receives HTTP requests
├── service/       → Business logic (coming in Session 5+)
├── repository/    → Talks to database (coming in Session 5+)
├── model/         → JPA entities (DB tables as Java classes)
├── dto/           → API input/output objects (coming in Session 5+)
├── security/      → JWT filters, auth config (coming later)
└── config/        → App configuration classes (coming later)
```

### The Golden Rule (from your PDF)

```
HTTP Request → Controller → Service → Repository → Database
                                              ← ← ←
```

**Never put business logic in controllers.** Never put DB calls in services. Each layer has ONE job.

### Why Layered Architecture?

| Benefit | What it means |
|---|---|
| **Testable** | Mock one layer to test another |
| **Swappable** | Change DB (Postgres → MySQL) without touching controllers |
| **Readable** | New developers immediately know where to look |
| **Safe** | Controllers don't accidentally write SQL |

### How Spring Finds These Classes

`@SpringBootApplication` on the main class enables **component scanning** — Spring recursively scans all sub-packages of `com.merosalary` at startup and registers any class annotated with:

- `@RestController`, `@Controller`
- `@Service`
- `@Repository`
- `@Component`
- `@Configuration`

This is why package location matters — if you put a class outside `com.merosalary`, Spring won't see it.

---

## Session 3 — First Controller & Running the App

### What We Built: HealthController
**File:** `src/main/java/com/merosalary/controller/HealthController.java`

```java
@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public String healthCheck() {
        return "MeroSalary API is running";
    }
}
```

### Annotations Explained

| Annotation | What it tells Spring |
|---|---|
| `@RestController` | This class handles HTTP requests and returns JSON/text (not HTML views) |
| `@RequestMapping("/api")` | All endpoints in this class start with `/api` |
| `@GetMapping("/health")` | This method handles GET requests at `/api/health` |

### Why `@RestController` = `@Controller` + `@ResponseBody`

- `@Controller` alone = traditional web controller, returns view names (HTML)
- `@ResponseBody` = "whatever I return, serialize it to JSON/text and send it back"
- `@RestController` combines both — the standard for REST APIs

### What This Proves

1. ✅ Spring Boot starts successfully
2. ✅ Tomcat listens on port 8080
3. ✅ Spring routes `GET /api/health` to our method
4. ✅ Response goes back to the browser

### Debugging Reality Check — What Went Wrong

**Real workflow:** run → see error → fix → run again. That IS development.

#### Error 1: `APPLICATION FAILED TO START — Failed to configure a DataSource`
**Why:** pom.xml had JPA + PostgreSQL driver, but `application.properties` had no DB URL. Spring Boot assumed a DB was wanted, couldn't find one.
**Fix:** Configured Postgres connection in properties (moved into Session 4's work).

#### Error 2: Whitelabel Error Page after login
**Why:** Spring Security's default = lock everything, redirect to `/login`. After logging in with the generated password, Spring sent browser to `/` (which doesn't exist).
**Fix:** Manually navigate to `/api/health` after login.

#### Error 3: Class name typo + missing method name + `static`
**Why:** Typo (`HeathController` vs `HealthController`), Java method syntax requires a name, and `static` methods don't work with Spring's bean instance model.
**Fix:** Fixed typo, added `healthCheck()` name, removed `static`.

### Spring Security Defaults (Learning Moment)

When `spring-boot-starter-security` is on the classpath, EVERY endpoint is protected by default. No config needed. Default behavior:
- Auto-generates a user `user` with a random password (printed in console at startup)
- Redirects unauthenticated requests to `/login` (built-in page)
- Session-based (cookie)

Looks like:
```
Using generated security password: b8735328-d723-4cbb-9992-d18b6d33d0fd
```

Later we'll replace this with custom JWT auth via `SecurityConfig`.

---

## Session 4 — Database & User Model

### What We Did

Three things:
1. **Configured PostgreSQL connection** in `application.properties`
2. **Built the `Role` enum** — limited set of user types
3. **Built the `User` JPA entity** — maps to `users` table

### 1. Database Configuration
**File:** `src/main/resources/application.properties`

```properties
spring.application.name=meroSalary

# Database connection
spring.datasource.url=jdbc:postgresql://localhost:5432/merosalary
spring.datasource.username=subashmoktan
spring.datasource.password=
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA settings
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

#### Breakdown:

| Property | Purpose |
|---|---|
| `datasource.url` | JDBC URL — protocol + host + port + DB name |
| `datasource.username/password` | DB credentials |
| `driver-class-name` | Tells JPA which SQL dialect to use |
| `ddl-auto=update` | Hibernate compares entities vs tables, adds missing columns/tables |
| `show-sql=true` | Prints every generated SQL query in the console (learning gold) |

#### `ddl-auto` modes — know these:
- `none` — do nothing
- `validate` — check tables match entities, fail if not
- `update` — add missing columns (what we use)
- `create` — drop and recreate tables on every start (**destroys data!**)
- `create-drop` — create on start, drop on shutdown (for tests)

**In production** → use `validate` + proper migration tools (Flyway/Liquibase). Never `update` or `create` in prod.

### 2. Role Enum
**File:** `src/main/java/com/merosalary/model/Role.java`

```java
public enum Role {
    ADMIN, EMPLOYEE, EMPLOYER
}
```

**Why enum?** A user's role can only be one of 3 values. Enums enforce this at compile time. String `"employeee"` (typo) → bug. Enum `Role.EMPLOYEE` → compiler blocks typos.

### 3. User Entity
**File:** `src/main/java/com/merosalary/model/User.java`

11 fields with annotations:

| Field | Type | Annotation(s) |
|---|---|---|
| `id` | `Long` | `@Id`, `@GeneratedValue(IDENTITY)` |
| `fullName` | `String` | `@Column(nullable = false)` |
| `email` | `String` | `@Column(nullable = false, unique = true)` |
| `password` | `String` | `@Column(nullable = false)` |
| `phoneNumber` | `String` | (nullable) |
| `role` | `Role` | `@Enumerated(EnumType.STRING)` |
| `photoUrl` | `String` | (nullable) |
| `address` | `String` | (nullable) |
| `isActive` | `boolean` | `@Column(nullable = false)`, `@Builder.Default = true` |
| `createdAt` | `LocalDateTime` | `@CreationTimestamp` |
| `updatedAt` | `LocalDateTime` | `@UpdateTimestamp` |

### Class-Level Annotations

| Annotation | Purpose |
|---|---|
| `@Entity` | This class maps to a DB table |
| `@Table(name = "users")` | **Critical** — `user` is reserved in Postgres |
| `@Data` (Lombok) | Auto getters/setters/toString/equals |
| `@NoArgsConstructor` | JPA **requires** an empty constructor |
| `@AllArgsConstructor` | Lets us pass all fields at once |
| `@Builder` | Fluent builder: `User.builder().email("x").build()` |

### Key Design Decisions

- **`phoneNumber` is a String, not Long** → Nepali numbers have leading zeros; phones aren't math
- **`photoUrl` is a String, not binary** → Store URL; keep files in S3/CDN/disk
- **`role` stored as STRING enum** → Safe against enum reordering (storing as ordinal would break if we add a role mid-list)
- **`isActive = true` via `@Builder.Default`** → New users are active by default; `@Builder.Default` is required because Lombok's `@Builder` ignores plain field initializers

### Database Normalization Decision (Important!)

We chose **ONE `users` table with a role column**, NOT three separate tables (`admins`, `employees`, `employers`).

**Why:**
- No duplicated fields (email, password, etc.)
- ONE login endpoint works for all roles
- Role-based permission checks are easy
- Employee/Employer-specific data goes in separate linked tables later, joined via `user_id`

This is standard **relational design**. You'll use this pattern constantly.

### What Happened When We Ran The App

Hibernate saw our `@Entity` + `ddl-auto=update` and generated SQL like:

```sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    phone_number VARCHAR(255),
    role VARCHAR(255),
    photo_url VARCHAR(255),
    address VARCHAR(255),
    is_active BOOLEAN NOT NULL,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6)
);
```

**We wrote zero SQL.** JPA generated it from our annotated Java class. 🪄

### Connected IntelliJ Database Tool

Configured IntelliJ's built-in database tool to connect to `merosalary` DB. Now we can:
- Browse tables visually
- Run SQL queries in a console
- See data in real-time as the app writes

### Pushed to GitHub

Using IntelliJ's **Git → GitHub → Share Project on GitHub**. Repo lives on personal GitHub, `master` branch.

---

## Errors We Hit (And What They Taught Us)

### ❌ `APPLICATION FAILED TO START — Failed to configure a DataSource`
**Cause:** pom.xml had `spring-boot-starter-data-jpa` and PostgreSQL driver, but no DB URL in properties. Spring Boot assumed you wanted a DB but didn't know which one.

**Lesson:** Either configure the DB, or exclude DataSource auto-configuration until you're ready. Dependencies cause side effects at startup.

---

### ❌ Whitelabel Error Page after login
**Cause:** Spring Security's default: **lock every endpoint**, redirect unauthenticated requests to `/login`. After logging in with the auto-generated password, Spring redirected to `/` — which has no handler → Whitelabel.

**Lesson:** Spring Security is aggressive out of the box. We hit `/api/health` directly after login and it worked. Later we'll write a `SecurityConfig` to explicitly permit public endpoints.

**Also learned:** The auto-generated password is printed in console at startup:
```
Using generated security password: b8735328-d723-...
```

---

### ❌ "Lombok requires enabled annotation processing"
**Cause:** Lombok generates getters/setters at compile time via an "annotation processor". IntelliJ must have this enabled.

**Fix:** Click the button in IntelliJ's notification — OR Settings → Build → Compiler → Annotation Processors → ✅ Enable.

**Lesson:** Lombok is not runtime magic — it's a compiler plugin. If the compiler isn't running it, your code won't compile.

---

### ❌ Wrong URL → `/api/health` not `/`
**Cause:** After login, Spring Security sent browser to `/`. Our endpoint is at `/api/health`.

**Lesson:** Browser URLs matter exactly. Always test the specific endpoint you wrote.

---

### ❌ Both timestamps using `@CreationTimestamp`
**Cause:** Copy-pasted, forgot to change the second one.

**Lesson:**
- `@CreationTimestamp` → set ONCE on insert
- `@UpdateTimestamp` → set on insert AND every update

If you leave both as `@CreationTimestamp`, `updatedAt` never changes. Silent bug — nothing breaks, data is just wrong.

---

### ❌ `public static String ()` — missing method name
**Lesson:** Java method syntax is strict: `[modifier] [returnType] [name]([params]) { }`. All 4 pieces are required.

**Also:** Never use `static` on Spring controller methods. Spring manages the controller as a **bean** (an instance). Static methods bypass the instance, breaking dependency injection.

---

### ❌ "Add `@Id` annotation" warning
**Cause:** JPA requires every entity to have a primary key. IntelliJ is smart enough to detect missing `@Id`.

**Lesson:** The red underline isn't always a compile error — sometimes it's a framework-specific warning. **Always hover over it** to read what it says.

---

## Key Gotchas Worth Remembering

| Thing | Watch out for |
|---|---|
| **Java field naming** | lowercase first letter: `address` ✅, `Address` ❌ |
| **Table name `user`** | RESERVED in Postgres — always use `@Table(name = "users")` |
| **`@Builder` + defaults** | Add `@Builder.Default` or Lombok ignores your default value |
| **Annotation processing** | Must be enabled in IntelliJ, or Lombok silently fails |
| **`ddl-auto=update`** | Adds columns, never removes. Safe but can drift — use proper migrations (Flyway/Liquibase) in production |
| **Adding NOT NULL column to existing table** | Fails if table has rows and no default. Plan schema changes carefully |
| **Enum in DB** | Always `@Enumerated(EnumType.STRING)` — never rely on enum ordinal |
| **Restart needed** | Hibernate only syncs schema at app startup — editing entity without restart does nothing |
| **Phone numbers** | Store as `String`, not numeric type |
| **Image files** | Store URL (`String`), not binary bytes |

---

## Project State at End of Session 4

### Files created:
```
src/main/java/com/merosalary/
├── MeroSalaryApplication.java       (existing — main class)
├── controller/
│   └── HealthController.java        (NEW)
└── model/
    ├── User.java                    (NEW — JPA entity)
    └── Role.java                    (NEW — enum)
```

### Database state:
- `merosalary` DB on `localhost:5432`
- `users` table auto-created with 11 columns
- 0 rows (no registration API yet)

### GitHub state:
- Project pushed to personal GitHub repo
- `master` branch

---

## Progress Checklist (Current)

- [x] Project created in IntelliJ
- [x] Package structure (`controller`, `model`) created
- [x] Health check endpoint running
- [x] PostgreSQL connected
- [x] User entity + Role enum created
- [x] `users` table auto-generated in DB
- [x] Project pushed to GitHub
- [ ] **UserRepository** (next — talks to `users` table)
- [ ] **DTOs** (LoginRequest, RegisterRequest, UserResponse)
- [ ] **AuthService** (registration logic, password hashing)
- [ ] **AuthController** (`/api/auth/register`, `/api/auth/login`)
- [ ] **JWT** token generation + validation filter
- [ ] **SecurityConfig** (permit public routes, secure the rest)
- [ ] Employee/Employer tables linked to User via `user_id`
- [ ] Admin dashboard
- [ ] React frontend
- [ ] Deployment

---

## What's Next — Session 5 Plan

### 1. `UserRepository` (5 lines of magic)
An interface extending `JpaRepository<User, Long>`. Spring Data JPA generates all CRUD methods (`save`, `findAll`, `findById`, etc.) automatically. You can also define custom finders like `findByEmail(String email)` just by naming a method — Spring implements it from the method name alone.

### 2. DTOs (Data Transfer Objects)
Don't expose your `User` entity directly in API responses (password would leak!). Create:
- `RegisterRequest` — input for signup
- `LoginRequest` — input for login
- `UserResponse` — safe output (no password)

### 3. AuthService + AuthController
Finally, real user registration — hashed password (BCrypt), save to DB.

### 4. JWT
Stateless tokens instead of session cookies. On login → server issues JWT → frontend stores it → sends with every request → server verifies.

---

## Cheat Commands

```bash
# Commit work
git add .
git commit -m "meaningful message"
git push

# Check what's changed
git status
git diff

# See commit history
git log --oneline
```

```sql
-- Check users table structure
\d users

-- See all users
SELECT * FROM users;

-- Count users
SELECT COUNT(*) FROM users;
```

---

*End of Session 4. You have a running backend with a real database. That's not nothing — that's the foundation.* 🏗️
