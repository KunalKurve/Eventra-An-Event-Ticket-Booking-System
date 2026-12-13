# Event Ticket Booking System

## Overview

Starter repository for the Incubyte Event Ticket Booking assessment. Feature implementation has not started.

## Stack choice

- Backend: Spring Boot 3.3, Java 21, Maven, Spring Web, Spring Data JPA, Spring Security, JJWT, Bean Validation, and PostgreSQL.
- Tests: JUnit 5, Mockito, and MockMvc through Spring Boot Test; H2 is available for tests, with JaCoCo for coverage.
- Frontend: Vite, React 18, Tailwind CSS, React Router, and axios (setup deferred).

## Architecture

- `backend/` contains the existing Maven project and Java sources. Its current application package remains `dev.kunal.tixly`; Java sources were left unchanged during bootstrap.
- `frontend/` has not been created yet and is deferred to a later task.
- `docker-compose.yml` provides the local PostgreSQL service.

## Setup (backend)

Requires JDK 21. From the repository root, run:

```sh
cd backend
./mvnw test
```

To start the local PostgreSQL database, run `docker compose up -d` from the repository root. The configured database, username, and password are all `booking`.

On backend startup, a development admin account is created if it does not already exist:

- Email: `admin@booking.test`
- Password: `Admin@123`

## Setup (frontend)

Deferred: the `frontend/` scaffold has not been created in this bootstrap pass.

## API reference

No API endpoints are implemented yet.

## Business rules

No booking business rules are implemented yet.

## Tests

Run the backend test suite with `cd backend && ./mvnw test`. The relocated starter currently contains a Spring application context-load test.

## Screenshots

No screenshots have been added yet.

## My AI Usage

Junie (JetBrains AI coding agent) was used to prepare this repository scaffold. See [`prompts/README.md`](prompts/README.md) for the verifiable session reference; no chat transcript export is included.