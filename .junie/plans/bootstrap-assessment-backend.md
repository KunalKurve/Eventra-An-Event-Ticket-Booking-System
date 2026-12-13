---
sessionId: session-261212-224149-128h
---

# Requirements

### Overview & Goals
Implement the complete backend API described in the assessment PDF, with test-first delivery, persistent event/booking/user data, JWT authentication, and transactional booking rules.

### Scope
- Implement every PDF endpoint in the agreed order: registration, login; event create, list, search; booking; cancellation; current-user bookings; then admin event update, delete, and add-seats.
- Add `Event`, `Booking`, and `User` entities, repositories, services, request/response records, authentication/security components, migrations, and the shared JSON error response.
- Keep business rules in services, database invariants in schema/entity constraints, and request validation/mapping/HTTP status handling in controllers.
- Retain the single conditional seat-reservation update; use only `CONFIRMED` and `CANCELLED`; add no strategy interfaces, scheduled jobs, or threaded concurrency test.
- Work under `backend/` and `frontend/`, plus the root `README.md` for the requested development admin credentials; do not commit.
- Frontend scope now includes login and registration pages, an events grid with search/filters and a booking modal, My Bookings with cancellation, and admin event-management forms; use Tailwind utility classes and provide loading and empty states on each page.
- Frontend authorization hides the admin navigation link for non-`ADMIN` users and renders a not-authorized page when they open `/admin` directly.

### Acceptance Criteria
- Implement all 11 PDF operations: `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/events`, `GET /api/events`, `GET /api/events/search`, `POST /api/events/{id}/book`, `POST /api/bookings/{id}/cancel`, `GET /api/bookings/me`, `PUT /api/events/{id}`, `DELETE /api/events/{id}`, and `POST /api/events/{id}/add-seats`.
- Registration creates a `USER` with a password hash; login issues a JWT. Protected routes authenticate bearer tokens; only `ADMIN` may create/update/delete events or add seats. Registration must not let clients self-assign the `ADMIN` role.
- The frontend shows the admin navigation link and admin page only to `ADMIN`; authenticated non-admin users opening `/admin` directly see a not-authorized page.
- Runtime datasource uses the PostgreSQL service from `docker-compose.yml`; H2 is configured only for tests. Provision the development admin `admin@booking.test` / `Admin@123` with a stored password hash only when the account does not exist, and document these credentials in the root README under backend setup.
- `Event` has a UUID ID, unique non-null event code, required name/venue/category/date-time/ticket price/available seats/creation timestamp; category is `CONCERT`, `CONFERENCE`, `SPORTS`, or `THEATRE`; price and seats cannot be negative.
- `Booking` has required user/event references, positive whole-number tickets, non-null total price/booked timestamp/status, and only `CONFIRMED` or `CANCELLED` status. `User` has a UUID ID, unique email, password hash, name, and `USER`/`ADMIN` role.
- Cover exactly six business rules: (1) event codes stay unique on create and update; (2) ticket quantity is a whole number of at least one; (3) tickets cannot exceed available seats and rejected booking leaves seats unchanged; (4) past events cannot be booked; (5) successful bookings persist user, event, tickets, booking time, status, and a `BigDecimal` price snapshot; (6) only the booking owner can cancel before event start, cancellation happens once, and seats are restored once. For rule 6, use four separate focused cancellation tests in sequence: non-owner receives 403, cancellation after event start is rejected, repeat cancellation is rejected, and seats are restored exactly once. The price-snapshot test checks two tickets at `500` produce `1000.00`, two at `499.99` produce `999.98`, and changing the event price later does not change the stored total.
- Use one test-first red/green cycle per endpoint contract and per designated business-rule test. Show each red before its implementation; after each green, show the result and stop for the user's commit before proceeding.
- `POST /api/events` rejects a missing name and a `ticketPrice` of `499.999` with HTTP 400 and a message naming the field. `BookRequest` contains only `tickets`; an unknown client-supplied `totalPrice` is rejected with HTTP 400.
- Return all errors using `{timestamp, status, error, message, path}`; validation and business-rule errors have human-readable messages.
- Keep `ticketPrice` and `totalPrice` as `NUMERIC(12,2)`/`BigDecimal`; calculate the snapshot as `ticketPrice × tickets` at scale 2 with `HALF_UP` and never accept a client-supplied total.
- After each source or test file is written, provide a one-line explanation of its purpose. Do not add a JaCoCo coverage threshold/gate.

# Technical Design

### Current Implementation
- `backend/pom.xml` is a Spring Boot `3.3.13` / Java 21 Maven project with Spring Web, Security, Data JPA, Validation, PostgreSQL, JJWT, H2 test support, Spring Boot Test, and JaCoCo; it has no migration dependency or coverage threshold.
- `backend/src/main/java/dev/kunal/tixly/TixlyApplication.java` is the only application source; `backend/src/main/resources/application.properties` only sets the application name; `backend/src/test/java/dev/kunal/tixly/TixlyApplicationTests.java` is the only test. No auth, entity, repository, service, controller, or exception patterns exist yet.
- `AGENTS.md` requires `com.incubyte.booking` packages, service-owned business rules, `BigDecimal`, record DTOs, transactional state changes, one `@RestControllerAdvice` error shape, test names `methodName_condition_expectedResult`, TDD one test at a time, and stopping after each green for the user's commit.

### Key Decisions
- Move application code and the context test into `com.incubyte.booking`, with `BookingApplication` as the root so Spring discovers the new components.
- Use UUID IDs, `EnumType.STRING`, `LocalDateTime`, and `BigDecimal` with explicit `NUMERIC(12,2)` columns. Registration assigns `USER`; admin accounts are provisioned by changing the stored role outside the public registration request.
- Configure PostgreSQL as the application datasource and H2 only in test resources. Provision `admin@booking.test` / `Admin@123` idempotently using a BCrypt password hash; expose these development credentials only in the root README under backend setup.
- Implement register/login through `AuthController` and `AuthService`; use Spring Security's `SecurityFilterChain` and a JJWT-backed `JwtAuthenticationFilter extends OncePerRequestFilter` for bearer-token authentication. Add the filter with `http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)`. In simple terms, this filter checks the token early on each request so Spring knows who is calling before a protected controller runs. Configure the chain's `AuthenticationEntryPoint` and `AccessDeniedHandler` to return the same error JSON for filter-chain 401/403 responses.
- Permit register/login without a token; require authentication for the other PDF routes and `ADMIN` for event create/update/delete and add-seats. Controllers obtain the authenticated UUID and pass it as a plain parameter to services; service code has no Spring Security dependency.
- Keep the PDF routes and methods exactly: auth register/login; events create/list/search/update/delete; booking create, add-seats, current-user list, and cancel. Use the user's specified order, with the current-user bookings route after cancellation and admin update/delete/add-seats last.
- Configure Jackson to reject unknown request properties so clients cannot supply server-owned values such as booking `totalPrice` or registration `role`.
- Use only atomic conditional seat updates, with the affected-row count as the reservation decision; do not use prior check-then-act, locks, retries, or strategy interfaces. Cancellation conditionally changes only `CONFIRMED` bookings and restores seats in the same transaction.
- Add Flyway Core and PostgreSQL support to version schema constraints consistently rather than relying on incidental Hibernate DDL; explain each dependency addition in one line during implementation.
- Enforce event-code uniqueness with a service pre-check for a clear error and a database unique constraint as the race-safe authority; translate a concurrent constraint failure into a readable client error.
- Keep business rules in services, input validation in DTOs, HTTP mapping in controllers, and the common error JSON in `@RestControllerAdvice`. Do not add scheduled jobs or a JaCoCo coverage gate.

### Data Models / Contracts
- `Event`: UUID primary key; unique, non-null `eventCode`; required name, venue, category, date/time, ticket price, seats available, and creation time. Persist category as a string; constrain `ticketPrice >= 0`, `seatsAvailable >= 0`, and category to the four PDF values. Use `@Column(nullable=false, precision=12, scale=2)` for price, `@DecimalMin("0.00")` and `@Digits(integer=10, fraction=2)` for input, `@PositiveOrZero` for seats, and `@Future` for event time. Search supports name, venue, category, date range, and price range.
- `Booking`: UUID primary key; non-null `ManyToOne` references to `User` and `Event`; positive integer ticket count; `totalPrice NUMERIC(12,2)`; booked time; status limited to `CONFIRMED` and `CANCELLED`. Enforce `CHECK (tickets >= 1)`, `CHECK (total_price >= 0)`, and the two allowed status values. Snapshot `event.ticketPrice.multiply(BigDecimal.valueOf(tickets)).setScale(2, RoundingMode.HALF_UP)` at booking time; the designated snapshot test also changes the event price and confirms the stored total remains unchanged. Never accept price from the request or cascade-delete booking history.
- `User`: UUID primary key; unique, non-null email; non-null password hash, name, and role (`USER` or `ADMIN`); constrain role to those two values. Hash passwords before persistence; reject attempts to set role in registration input; provision admin accounts outside public registration.
- Define record DTOs for `RegisterRequest`, `LoginRequest`, token/auth response, `EventRequest`/`EventResponse`, `BookRequest` (tickets only), `AddSeatsRequest` (seats only), and booking responses. Use `@NotNull`/`@NotBlank`, `@Positive`, `@PositiveOrZero`, `@DecimalMin`, `@Digits`, and `@Future` as appropriate; fail unknown JSON properties.
- `EventRepository.reserveSeats(UUID eventId, int n): int` performs `UPDATE Event e SET e.seatsAvailable = e.seatsAvailable - :n WHERE e.id = :id AND e.seatsAvailable >= :n`; `BookingRepository.markCancelled(UUID bookingId): int` changes only a `CONFIRMED` booking; `EventRepository.addSeats(UUID eventId, int n): int` increments seats. Add a one-line comment above each modifying query explaining that its affected-row count, not a prior read, decides the outcome.
- Keep reservation plus booking insert, cancellation plus seat restoration, add-seats, and other state-changing service operations transactional. Database migration owns primary/unique/foreign keys, not-null fields, and checks.

### Components & Flow
- `AuthController` validates register/login records and delegates to `AuthService`; `AuthService` hashes/registers users and authenticates login, while `JwtService` signs and validates tokens. `SecurityConfig` builds a stateless `SecurityFilterChain`, permits auth endpoints, applies role rules, and inserts `JwtAuthenticationFilter` before `UsernamePasswordAuthenticationFilter`.
- `EventController` handles create/list/search/update/delete mapping and HTTP responses; `EventService` owns event rules, duplicate-code pre-checks, and persistence. The service layer remains the sole home of business rules.
- `BookingController` extracts the authenticated UUID and passes it as a plain parameter to `BookingService`; the service handles booking, current-user booking retrieval, cancellation, and seat addition. For booking, `reserveSeats` is the only availability decision; a zero-row update becomes a human-readable 400. For cancellation, ownership and event-start checks run before `markCancelled`; the state transition and seat restoration share a transaction.
- `@RestControllerAdvice` and the shared error response record emit `{timestamp, status, error, message, path}` for MVC validation/business errors; Spring Security's `AuthenticationEntryPoint` and `AccessDeniedHandler` use that same response shape for authentication/authorization failures.

```mermaid
graph LR
AuthController --> AuthService
AuthService --> UserRepository
AuthService --> JwtService
Request --> JwtAuthenticationFilter
JwtAuthenticationFilter --> SecurityContext
SecurityContext --> EventBookingControllers
EventBookingControllers --> EventBookingServices
EventBookingServices --> Repositories
Repositories --> PostgreSQL
SecurityConfig --> JwtAuthenticationFilter
```

### File Structure
- Move `backend/src/main/java/dev/kunal/tixly/TixlyApplication.java` and its context test into `com/incubyte/booking/` as `BookingApplication.java` and `BookingApplicationTests.java`.
- Add entities/enums in `backend/src/main/java/com/incubyte/booking/domain/`; repositories in `repository/`; services in `service/`; controllers and request/response records in `web/`; `SecurityConfig`, `JwtAuthenticationFilter`, and `JwtService` in `security/`; and `ApiException`, error response, and advice in `exception/`.
- Add Flyway migration(s) under `backend/src/main/resources/db/migration/` for users, events, bookings, keys, nullability, and checks; update `backend/pom.xml` only for Flyway Core and its PostgreSQL support module, explaining each dependency's purpose.
- Configure PostgreSQL and unknown-property rejection in `backend/src/main/resources/application.properties`, H2 in test-only properties, and add tests under matching `backend/src/test/java/com/incubyte/booking/` packages. Update root README with the fixed development admin credentials.

### Risks
- Event-code pre-checks are not race protection; rely on the database unique constraint and map concurrent violations to a readable error.
- Bulk JPQL updates bypass managed entity state; use affected-row counts for decisions and avoid stale seat values.
- Cancellation state change and seat restoration must roll back together; ownership and event-start checks must happen before mutation.
- Token parsing must happen in the configured Spring Security chain before protected controllers run; endpoint tests should prove principal UUID and admin-role mapping without putting security classes in services.

# Testing

### Validation Approach
- Write and run one failing test before implementing each of the 11 endpoint contracts and each of the six designated business rules; a single focused test may count for both an endpoint and a rule when it directly verifies both, avoiding duplicate tests for the same behavior. Show red, implement only that slice, run its targeted green test, and stop for the user's commit.
- Keep focused tests for each designated rule: unique event code on create/update; tickets >= 1; tickets <= available seats with unchanged inventory on rejection; no booking past event time; complete booking record with a price snapshot; and cancellation ownership, before-start eligibility, repeat rejection, and one-time seat restoration. Test the four cancellation conditions in separate, sequential red/green cycles.
- Endpoint tests cover registration, login/token issuance, event create/list/search, booking, cancellation, current-user bookings, admin update/delete, and admin add-seats, including authentication/role boundaries.
- Retain the atomic `reserveSeats` predicate and zero-row decision; do not add a threaded concurrency test, extra strategy abstraction, scheduled job, or JaCoCo coverage gate.
- Verify the filter is wired into `SecurityFilterChain` before `UsernamePasswordAuthenticationFilter` and that 401/403 responses share the required JSON shape; run targeted tests after each change and the complete backend suite after the implementation sequence is explicitly authorized to continue.

# Delivery Steps

### ✓ Step 1: Implement registration, login, and JWT request authentication
Registration and login issue and validate JWTs, and protected requests reach controllers with an authenticated principal.
- First add/run the registration test, then implement only registration and stop after its green for the user's commit; repeat that red/green/stop cycle for login.
- Add `AuthController`, `AuthService`, `JwtService`, the user persistence needed by those operations, `SecurityConfig`, and `JwtAuthenticationFilter` in test-driven increments; provision `admin@booking.test` / `Admin@123` with a password hash only if it does not exist, and document the credentials under backend setup in the root README.
- Insert the filter into the `SecurityFilterChain` with `addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)`; explain simply that it checks the bearer token early on each request and tells Spring the caller's identity.
- Ensure registration assigns `USER` and does not accept a caller-supplied role; permit register/login without a token and protect the remaining routes.
- Add only the Flyway modules needed for versioned PostgreSQL schema constraints, with a one-line reason for each dependency.

### ✓ Step 2: Implement event create, list, and search endpoints
Admins can create events, and authenticated users can list upcoming events and search by the PDF's supported criteria.
- In the requested order, test-first implement `POST /api/events`, `GET /api/events`, then `GET /api/events/search`; for each endpoint, show one red, implement only that contract, show green, and stop for the user's commit.
- Validate required event fields and return upcoming events from the list endpoint; support name, venue, category, date-range, and price-range search inputs.
- Keep creation admin-only and map validation/business errors to the standard error response; defer the single event-code uniqueness-rule test until the update operation exists in Step 6.

### ✓ Step 3: Implement booking and the four booking rules
Authenticated users can book valid quantities for future events, and each confirmed booking stores its booking-time price snapshot.
- Add the `POST /api/events/{id}/book` endpoint test first and implement only its request/response contract before stopping at green.
- Add one designated failing test for each of the four booking rules in order: positive whole ticket quantity; requested tickets not exceeding availability with no seat change on rejection; reject past events; persist the complete booking record and `BigDecimal` snapshot.
- Use `BookRequest` with only `tickets`; calculate `ticketPrice × tickets` with scale 2 and `HALF_UP`, never accept a caller-provided total.
- Use `EventRepository.reserveSeats` as a conditional decrement (`seatsAvailable >= :n`) and interpret zero affected rows as the reservation decision; never use check-then-act or a threaded test.
- Persist booking and seat decrement in one transaction, with status `CONFIRMED`.

### ✓ Step 4: Implement cancellation
A user can cancel only their own booking before the event starts, and the confirmed booking's seats are restored exactly once.
- Add one failing cancellation endpoint test first for `POST /api/bookings/{id}/cancel`; implement the route and response only after showing red, then show green and stop for the user's commit.
- Add four separate focused tests in order: another user's cancellation returns 403; cancellation after event start is rejected; a second cancellation is rejected; and seats are restored exactly once. For each, run the test before any related implementation change, report the actual red or existing green honestly, and stop after its green for the user's commit before proceeding.
- Use `BookingRepository.markCancelled` conditional on `CONFIRMED`; zero affected rows rejects a repeat cancellation, and restore seats in the same transaction.
- Return HTTP 403 for another user's booking and a readable client error for an already-cancelled or not-yet-eligible booking.

### ✓ Step 5: Implement the current-user bookings endpoint
An authenticated user can retrieve only their own bookings through `GET /api/bookings/me`.
- Add and run the endpoint test before implementation; verify it returns the caller's booking records and excludes another user's bookings.
- Extract the UUID from the authenticated principal in the controller and pass it as a plain `UUID userId` to the service.
- Stop after the targeted test passes for the user's commit.

### ✓ Step 6: Implement admin event update and delete
Admins can update and delete events, with event-code uniqueness preserved on updates and bookings protected from accidental history loss.
- Test-first implement `PUT /api/events/{id}` and then `DELETE /api/events/{id}`, one endpoint red/green cycle at a time, stopping for the user's commit after each green.
- Add the single designated event-code uniqueness-rule test after update is available; cover duplicate codes on both create and update, use an update pre-check that excludes the current event, retain the DB unique constraint as authority, and map conflicts to a human-readable error.
- Restrict both routes to `ADMIN`; prevent deletion from cascading away booking history.

### ✓ Step 7: Implement admin add-seats
An admin can add seats to an event through `POST /api/events/{id}/add-seats`.
- Add and run the endpoint test before implementation; require `ADMIN`, validate a positive seat count, and update the event transactionally.
- Verify a non-admin is forbidden and that successful addition increases available seats by the requested amount.
- Stop after the targeted green for the user's commit; do not add scheduled jobs, strategy interfaces, a threaded concurrency test, or a JaCoCo coverage gate.

### ✓ Step 8: Scaffold frontend authentication foundation
Create the requested Vite/React/Tailwind frontend with an Axios client that attaches the stored JWT and an AuthContext for login state.
- Add the frontend scaffold under `frontend/` without changing backend files or unrelated root documentation.
- Add a minimal API client and auth context that stores/clears the token and exposes login state.
- Show the frontend file tree and stop; do not continue to pages or other frontend features.

### ✓ Step 9: Add the login page
Create a Tailwind-styled login page wired to the existing `AuthContext` login operation.
- Write one focused login-page test first, run it red, implement only the login page, then run its test and production build and stop for review.
- Show a loading state during login and a readable error on failure; link to registration.

### ✓ Step 10: Add the registration page
Create a Tailwind-styled registration page that submits name, email, and password and then directs the user to login.
- Write one focused registration-page test first, run it red, implement only this page and its registration API call, then run its test and production build and stop for review.
- Show loading and submission error states; link back to login.

### ✓ Step 11: Add the events grid and filters
Show upcoming events in a Tailwind grid with search, supported category/date/price filters, and a booking modal that disables booking for sold-out or started events.
- Write one focused events-page test first and run it red; implement the page and booking modal with loading, empty, and error states, then run its targeted green test before proceeding directly to Step 12 without a review pause.
- Use the existing Axios client and the backend search query parameters; do not change backend code.

### ✓ Step 12: Add My Bookings and cancellation
Show the authenticated user's bookings and allow cancellation of eligible bookings.
- Write one focused bookings-page test first and run it red; implement the page and cancellation request with loading, empty, and error states, then run its targeted green test before proceeding directly to Step 13 without a review pause.
- Use the existing Axios client and backend routes; do not change backend code.

### ✓ Step 13: Add admin event-management forms
Allow administrators to create, update, delete, and add seats to events using the existing backend routes.
- Write one focused admin-page test first and run it red; implement Tailwind forms with loading, empty, and error states, then run its targeted green test. After all three frontend steps are complete, run the frontend test suite and production build.
- Use the existing Axios client and backend routes; do not change backend code.

### ✓ Step 14: Guard frontend admin navigation and route
Only users with the `ADMIN` role see the admin navigation link or admin page; a non-admin visiting `/admin` directly sees a not-authorized page.
- Add one focused frontend test for hidden navigation and direct-route denial, run it red, implement the smallest role-aware auth and route changes, then run it green.
- Keep the check in the frontend for user experience; backend authorization remains authoritative.

### ✓ Step 15: Seed demo events only outside tests
When the `demo` profile is active and `test` is not, seed 12 varied events without modifying existing event records.
- Write and run one focused test before adding the seeder; verify all four categories and variation in venues, dates, and prices.
- Implement the seeder as a `CommandLineRunner` with the profile expression `demo & !test`; skip event codes that already exist so demo restarts do not duplicate records.
- Run the focused test and stop after the green for review.