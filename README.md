# Event Ticket Booking System

## Overview

An event ticket booking application with JWT authentication, event discovery and administration, and booking/cancellation flows. The backend persists users, events, and bookings in PostgreSQL; the React frontend provides login, registration, event search, booking, and administration pages.

## Stack choice

- Backend: Spring Boot 3.3.13, Java 21, Maven, Spring Web, Spring Data JPA, Spring Security, JJWT, Bean Validation, Flyway, and PostgreSQL 16.
- Database: PostgreSQL is the runtime database; H2 is configured only for tests. Flyway applies the database migrations.
- Frontend: Vite, React 18, Tailwind CSS, React Router, and axios.
- Tests: JUnit 5, Mockito, MockMvc, Vitest, and React Testing Library; JaCoCo is configured for reports without a coverage gate.

## Architecture

- `backend/` contains the Spring API, with controllers and record DTOs in `web/`, business rules in services, JPA entities and repositories, JWT security, shared JSON errors, and versioned Flyway migrations.
- `frontend/` contains the Vite/React application. Its Axios client sends the stored JWT as a bearer token; pages cover authentication, event search and booking, My Bookings, and admin event management.
- Protected API requests authenticate through a Spring Security JWT filter. Event creation, update, deletion, and seat additions require the `ADMIN` role.
- `docker-compose.yml` starts the local PostgreSQL service. API errors use `{timestamp, status, error, message, path}`.

## Setup (backend)

Requires JDK 21 and Docker Compose. From the repository root, start PostgreSQL and the backend:

```sh
docker compose up -d
./backend/mvnw -f backend/pom.xml spring-boot:run
```

The API is available at `http://localhost:8080/api`. The local database, username, and password are all `booking`. Runtime connection settings can be overridden with `BOOKING_DB_URL`, `BOOKING_DB_USERNAME`, and `BOOKING_DB_PASSWORD`; set `BOOKING_JWT_SECRET` to a secure signing key outside local development.

On startup, a development-only seed creates this admin account only if it does not already exist:

- Email: `admin@booking.test`
- Password: `Admin@123`

Run the backend tests from the repository root with:

```sh
./backend/mvnw -f backend/pom.xml test
```

Maven tests activate the `test` profile and use the in-memory H2 database; the runtime application uses PostgreSQL.

## Setup (frontend)

Requires Node.js and npm. From the repository root, install dependencies and start the Vite development server with the backend API URL:

```sh
npm --prefix frontend install
VITE_API_BASE_URL=http://localhost:8080/api npm --prefix frontend run dev
```

The frontend is then available at the local URL printed by Vite. Its default API base is `/api`; set `VITE_API_BASE_URL` when the backend runs on a different origin.

## API reference

All routes below are under `/api`. Except for registration and login, send `Authorization: Bearer <JWT>`. Event administration routes require `ADMIN`.

| Method | Path | Access | Purpose |
| --- | --- | --- | --- |
| `POST` | `/api/auth/register` | Public | Register a user; the role is assigned as `USER`. Returns `201`. |
| `POST` | `/api/auth/login` | Public | Authenticate and receive a JWT. Returns `200`. |
| `POST` | `/api/events` | `ADMIN` | Create an event. Returns `201`. |
| `GET` | `/api/events` | Authenticated | List upcoming events. Returns `200`. |
| `GET` | `/api/events/search` | Authenticated | Search upcoming events. Optional query parameters: `name`, `venue`, `category`, `startDateTime`, `endDateTime`, `minPrice`, `maxPrice`. Returns `200`. |
| `POST` | `/api/events/{id}/book` | Authenticated | Book tickets; body contains `tickets` only. Returns `201`. |
| `POST` | `/api/bookings/{id}/cancel` | Authenticated owner | Cancel an eligible booking. Returns `200`. |
| `GET` | `/api/bookings/me` | Authenticated | List the caller's bookings. Returns `200`. |
| `PUT` | `/api/events/{id}` | `ADMIN` | Update an event. Returns `200`. |
| `DELETE` | `/api/events/{id}` | `ADMIN` | Delete an event. Returns `204`. |
| `POST` | `/api/events/{id}/add-seats` | `ADMIN` | Add seats; body contains `seats`. Returns `200`. |

Search date-time values use ISO local date-time format. Event categories are `CONCERT`, `CONFERENCE`, `SPORTS`, and `THEATRE`.

## Business rules

- Event codes are unique on creation and update; the service checks for duplicates and the database unique constraint is the final safeguard.
- Ticket quantities must be positive whole numbers. A booking cannot exceed the available seats; a single conditional database update reserves seats, and an unsuccessful reservation leaves inventory unchanged.
- Events that have already started cannot be booked.
- A confirmed booking records its user, event, ticket count, booking time, status, and a `BigDecimal` total-price snapshot (`ticketPrice × tickets`, scale 2, `HALF_UP`). The client cannot provide the total price.
- Only the booking owner can cancel, and only before the event starts. A confirmed booking can be cancelled once; cancellation and exactly-once seat restoration occur in the same transaction.
- Registration always creates a `USER`; admin-only event operations are protected by role-based authorization.

## Tests

Verified from the repository root:

| Command | Result |
| --- | --- |
| `./backend/mvnw -f backend/pom.xml test` | 30 tests passed; 0 failures, errors, or skips. |
| `npm --prefix frontend test` | 6 tests passed across the auth reducer and five page test files. |
| `npm --prefix frontend run build` | Production build succeeded; Vite transformed 101 modules. |

The frontend test run emitted non-blocking React Router future-flag warnings.

## Screenshots

![Registration page](screenshots/Screenshot%202026-12-13%20at%2020.50.35.png)
Registration page for creating an event-booking account.

![Login page](screenshots/Screenshot%202026-12-13%20at%2020.50.44.png)
Login page for signing in to the application.

![My Bookings page](screenshots/Screenshot%202026-12-13%20at%2020.52.04.png)
My Bookings page showing a confirmed booking and its cancellation action.

![Admin event management page](screenshots/Screenshot%202026-12-13%20at%2020.52.15.png)
Admin page for creating events and managing existing event details and seats.

![Events page](screenshots/Screenshot%202026-12-13%20at%2021.14.16.png)
Events page showing event search filters and the upcoming-event grid.

## My AI Usage