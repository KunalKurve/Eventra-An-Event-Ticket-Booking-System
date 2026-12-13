# Eventra — Event Ticket Booking System

## Overview

An event ticket booking application with JWT authentication, event discovery and administration, and booking/cancellation flows. The backend persists users, events, and bookings in PostgreSQL; the React frontend provides login, registration, event search, booking, and administration pages.

## GitHub repository status

- No releases published
- No packages published

## Live demo

- App: [https://eventra-kunalkurve219-6450s-projects.vercel.app](https://eventra-kunalkurve219-6450s-projects.vercel.app)
- Backend API: [https://eventra-an-event-ticket-booking-system.onrender.com](https://eventra-an-event-ticket-booking-system.onrender.com). The root path (`/`) returns `401 Unauthorized` by design because API routes require authentication.

## Stack choice

- Backend: Spring Boot 3.3.13, Java 21, Maven, Spring Web, Spring Data JPA, Spring Security, JJWT, Bean Validation, Flyway, and PostgreSQL 16.
- Database: PostgreSQL is the runtime database; H2 is configured only for tests. Flyway applies the database migrations.
- Frontend: Vite, React 18, Tailwind CSS, React Router, and axios.
- Tests: JUnit 5, Mockito, MockMvc, Vitest, and React Testing Library; JaCoCo is configured for reports without a coverage gate.

The brief lists Node/TypeScript, Python or Ruby for the backend. I chose Spring Boot deliberately rather than by oversight: I am strongest in Java, and the graded parts of this kata are test-first delivery, layered design and business-rule correctness, all of which I can demonstrate more convincingly on a stack I know well. The frontend follows the brief exactly: HTML5, CSS3, Tailwind and React.

## Architecture

- `backend/` contains the Spring API, with controllers and record DTOs in `web/`, business rules in services, JPA entities and repositories, JWT security, shared JSON errors, and versioned Flyway migrations.
- `frontend/` contains the Vite/React application. Its Axios client sends the stored JWT as a bearer token; pages cover authentication, event search and booking, My Bookings, and admin event management.
- Protected API requests authenticate through a Spring Security JWT filter. Event creation, update, deletion, and seat additions require the `ADMIN` role.
- `docker-compose.yml` starts the local PostgreSQL service. API errors use `{timestamp, status, error, message, path}`.

Layering: controllers translate HTTP and validate DTOs, services own every business rule, repositories own persistence (including the conditional seat update), and one `@RestControllerAdvice` produces the shared error shape. No business rule lives in a controller.

## Setup (backend)

Requires JDK 21 and Docker Compose. From the repository root, start PostgreSQL and the backend:

```sh
docker compose up -d
./backend/mvnw -f backend/pom.xml spring-boot:run
```

The API is available at `http://localhost:8080/api`. The local database, username, and password are all `booking`. Runtime connection settings can be overridden with `BOOKING_DB_URL`, `BOOKING_DB_USERNAME`, and `BOOKING_DB_PASSWORD`; set `BOOKING_JWT_SECRET` to a secure signing key outside local development.

If Docker is not available, point `BOOKING_DB_URL` at any PostgreSQL instance, including a free hosted one such as Neon.

On startup, a development-only seed creates this admin account only if it does not already exist:

- Email: `admin@booking.test`
- Password: `Admin@123`

Run the backend tests from the repository root with:

```sh
./backend/mvnw -f backend/pom.xml test
```

Maven tests activate the `test` profile and use the in-memory H2 database; the runtime application uses PostgreSQL. Flyway applies the migrations on startup, and Hibernate runs with `ddl-auto=validate`, so the entities must match the migrated schema.

## Setup (frontend)

Requires Node.js and npm. From the repository root, install dependencies and start the Vite development server with the backend API URL:

```sh
npm --prefix frontend install
VITE_API_BASE_URL=http://localhost:8080/api npm --prefix frontend run dev
```

The frontend is then available at the local URL printed by Vite. Its default API base is `/api`; set `VITE_API_BASE_URL` when the backend runs on a different origin.

## API reference

All routes below are under `/api`. Except for registration and login, send `Authorization: Bearer <JWT>`. Event administration routes require `ADMIN`.


| Method   | Path                         | Access              | Purpose                                                                                                                                                |
| -------- | ---------------------------- | ------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------ |
| `POST`   | `/api/auth/register`         | Public              | Register a user; the role is assigned as `USER`. Returns `201`.                                                                                        |
| `POST`   | `/api/auth/login`            | Public              | Authenticate and receive a JWT. Returns `200`.                                                                                                         |
| `POST`   | `/api/events`                | `ADMIN`             | Create an event. Returns `201`.                                                                                                                        |
| `GET`    | `/api/events`                | Authenticated       | List upcoming events. Returns `200`.                                                                                                                   |
| `GET`    | `/api/events/search`         | Authenticated       | Search upcoming events. Optional query parameters: `name`, `venue`, `category`, `startDateTime`, `endDateTime`, `minPrice`, `maxPrice`. Returns `200`. |
| `POST`   | `/api/events/{id}/book`      | Authenticated       | Book tickets; body contains `tickets` only. Returns `201`.                                                                                             |
| `POST`   | `/api/bookings/{id}/cancel`  | Authenticated owner | Cancel an eligible booking. Returns `200`.                                                                                                             |
| `GET`    | `/api/bookings/me`           | Authenticated       | List the caller's bookings. Returns `200`.                                                                                                             |
| `PUT`    | `/api/events/{id}`           | `ADMIN`             | Update an event. Returns `200`.                                                                                                                        |
| `DELETE` | `/api/events/{id}`           | `ADMIN`             | Delete an event. Returns `204`.                                                                                                                        |
| `POST`   | `/api/events/{id}/add-seats` | `ADMIN`             | Add seats; body contains `seats`. Returns `200`.                                                                                                       |


Search date-time values use ISO local date-time format. Event categories are `CONCERT`, `CONFERENCE`, `SPORTS`, and `THEATRE`.

## Business rules

- Event codes are unique on creation and update; the service checks for duplicates and the database unique constraint is the final safeguard.
- Ticket quantities must be positive whole numbers. A booking cannot exceed the available seats; a single conditional database update reserves seats, and an unsuccessful reservation leaves inventory unchanged.
- Events that have already started cannot be booked.
- A confirmed booking records its user, event, ticket count, booking time, status, and a `BigDecimal` total-price snapshot (`ticketPrice × tickets`, scale 2, `HALF_UP`). The client cannot provide the total price.
- Only the booking owner can cancel, and only before the event starts. A confirmed booking can be cancelled once; cancellation and exactly-once seat restoration occur in the same transaction.
- Registration always creates a `USER`; admin-only event operations are protected by role-based authorization.

## Design decisions

| Decision | Why |
| --- | --- |
| JWT in a `OncePerRequestFilter` inside the security chain | Authentication belongs before controller dispatch; an MVC interceptor runs after the security context is set |
| Conditional seat update instead of a lock or retry loop | The database arbitrates contention; the affected-row count is the decision, so a rejected booking cannot change inventory |
| `BigDecimal` with `NUMERIC(12,2)` | Exact money arithmetic, and the Java scale matches the column scale so nothing is rounded at persist time |
| Non-null constraints on all mandatory fields | Nullability and value validation are different problems, and both are enforced |
| Only `CONFIRMED` and `CANCELLED` | The brief defines two states and there is no payment step, so a hold-and-expire model would be invented scope |
| `BookRequest` carries only `tickets` | Unknown JSON properties are rejected, so a client cannot supply its own total price |

Ambiguities resolved explicitly: event reads require a token while only mutations require `ADMIN`; "upcoming" excludes past events from both listing and search; deleting an event does not cascade into booking history.

## Tests

Verified from the repository root:


| Command                                  | Result                                                           |
| ---------------------------------------- | ---------------------------------------------------------------- |
| `./backend/mvnw -f backend/pom.xml test` | 30 tests passed; 0 failures, errors, or skips.                   |
| `npm --prefix frontend test`             | 6 tests passed across the auth reducer and five page test files. |
| `npm --prefix frontend run build`        | Production build succeeded; Vite transformed 101 modules.        |


The frontend test run emitted non-blocking React Router future-flag warnings.

### TDD trail

Each behaviour was written as a failing test first: the red commit contains only the test, and the next commit contains only enough code to pass it. Examples from `git log --oneline`:

| Red | Green |
| --- | --- |
| `test: login contract returns a token and 401 on bad password` | `feat: login returns a JWT` |
| `test: only an admin can create an event` | `feat: only an admin can create an event` |
| `test: reject non-positive ticket counts` | `feat: reject bookings that exceed available seats` |
| `test: cancellation restores exactly the booked seats` | `feat: cancel a booking and restore its seats` |

A few tests passed the moment they were written because an earlier rule already implemented the behaviour. Those are recorded honestly in their commit bodies as regression checks rather than presented as red steps.

## Screenshots

![Events page with search filters and the upcoming-event grid](screenshots/Screenshot%202026-12-13%20at%2021.14.16.png)
Events page showing event search filters and the upcoming-event grid.

![Login page](screenshots/Screenshot%202026-12-13%20at%2020.50.44.png)
Login page for signing in to the application.

![Registration page](screenshots/Screenshot%202026-12-13%20at%2020.50.35.png)
Registration page for creating an event-booking account.

![My Bookings page](screenshots/Screenshot%202026-12-13%20at%2020.52.04.png)
My Bookings page showing a confirmed booking and its cancellation action.

![Admin event management page](screenshots/Screenshot%202026-12-13%20at%2020.52.15.png)
Admin page for creating events and managing existing event details and seats.

## My AI Usage

**Tools used:** JetBrains Junie for implementation, and a general chat assistant for design questions and reviewing trade-offs.

**How I used them:**

1. **Plan before code.** I mapped the brief to a build order first, and settled the decisions that shape everything else — how seats are decremented, how the booking total is stored, what the error envelope looks like — before any file was written.
2. **Red before green.** For each behaviour I asked for the failing test only, ran it to confirm the failure, and committed that red state before any implementation existed. The endpoint code came in the following commit.
3. **Small, reviewable diffs.** Every commit body says *why* the change exists, not just what changed. AI-assisted commits carry a `Co-authored-by` trailer, and the raw sessions are exported unedited into `prompts/`.
4. **Verification.** I ran the full suite after every change, then ran the application against PostgreSQL and exercised registration, login and an admin-only route with real requests, which is how I confirmed Flyway, the JWT filter and the seeded admin work outside the test profile.

**Decisions I pushed back on or corrected:**

- Rejected a threaded concurrency test and a JaCoCo coverage gate as out of scope for this brief, and kept the conditional seat update that the test would have exercised.
- Rejected a `PENDING` booking state with a scheduled expiry job: there is no payment step, so the brief's two states are the correct state machine.
- Rejected extra abstraction — a seat-reservation strategy interface — for a single booking flow.
- Rejected writing a deliberately wrong implementation to manufacture a red test for the price-change behaviour once the snapshot was already correct. It is documented as a regression check instead.
- Fixed an unmapped route returning `500` instead of `404`, after noticing it during an unrelated test, so genuine errors are not hidden later.

**Reflection:** AI compressed the mechanical work — boilerplate, DTO validation, wiring, documentation — which left my time for the parts that decide the marks: the business rules, the failure modes, and being able to explain each decision. The risk is accepting plausible code nobody has run, so every step ended with a failing test or a real request proving the behaviour. The `prompts/` folder contains the raw sessions, including the questions I asked and the answers I chose to override.

## Known limitations / next steps

- No refresh tokens or token revocation; a token stays valid until it expires.
- No rate limiting on the auth endpoints.
- No pagination on event search.
- No email verification or password reset.
- Seat correctness is enforced by the conditional update, but the suite has no threaded concurrency test.
- The frontend is covered by component tests rather than a browser E2E suite.
