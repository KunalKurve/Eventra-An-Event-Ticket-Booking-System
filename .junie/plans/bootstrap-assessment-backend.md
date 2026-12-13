---
sessionId: session-261212-224149-128h
---

# Requirements

### Overview & Goals
Deploy the existing event-booking application with its Spring API on Render and its Vite frontend on Vercel, using a PostgreSQL runtime database and a working browser-to-API CORS configuration.

### Scope
- Prepare the backend to bind to Render's injected `PORT` while retaining port `8080` for local runs.
- Align the Axios client with the requested `VITE_API_BASE_URL` full API URL, including `/api`, while preserving the local relative `/api` fallback.
- Configure Render with the `backend/` root, Maven package command, executable JAR command, PostgreSQL connection settings, and JWT secret.
- Configure Vercel with the `frontend/` root and `VITE_API_BASE_URL`; after Vercel supplies its production origin, set that exact origin in Render's `APP_CORS_ORIGIN` and redeploy the backend.
- Verify the live flow by registering, logging in, and booking a ticket for a future event; create a future event with the seeded admin first if the deployment has no event data.
- Keep secrets in provider environment settings only. Do not change API contracts, business rules, database schema, or add deployment dependencies.

### Acceptance Criteria
- Backend configuration uses `server.port=${PORT:8080}` and the existing Spring Boot Maven plugin builds `target/booking-backend-*.jar`.
- Render build and launch settings are `./mvnw clean package -DskipTests` and `java -jar target/booking-backend-*.jar`, with service root `backend`.
- Render receives `BOOKING_DB_URL=jdbc:postgresql://ep-holy-bonus-bi55oum3.c-5.ap-southeast-1.aws.neon.tech/neondb?sslmode=require`, `BOOKING_DB_USERNAME`, `BOOKING_DB_PASSWORD`, and a strong `BOOKING_JWT_SECRET`; credentials and the signing secret are configured in Render only and never committed.
- Vercel uses service root `frontend` and `VITE_API_BASE_URL=https://eventra-an-event-ticket-booking-system.onrender.com/api`; the Axios client uses that full URL without appending another `/api`.
- Render's `APP_CORS_ORIGIN` is the deployed Vercel origin (scheme and host only), and the backend is redeployed after setting it.
- The security chain uses default CORS support and permits `OPTIONS /**` before authorization rules so preflight requests do not require a token.
- The deployed browser app can register, log in, load events, and complete a booking against the Render API.

# Technical Design

### Current Implementation
- `backend/pom.xml` is a Spring Boot `3.3.13` / Java 21 Maven project with the Spring Boot Maven packaging plugin, so `package` produces an executable backend JAR.
- `backend/src/main/resources/application.properties` already reads `BOOKING_DB_URL`, `BOOKING_DB_USERNAME`, `BOOKING_DB_PASSWORD`, and `BOOKING_JWT_SECRET`; it currently has no `server.port` setting, so Render's injected port is not yet selected explicitly.
- `backend/src/main/java/com/incubyte/booking/security/SecurityConfig.java` reads `APP_CORS_ORIGIN` with a localhost default and enables it for `/api/**` in the `SecurityFilterChain`.
- `frontend/src/api/client.js` reads `VITE_API_BASE_URL` as the full API URL without appending a path, while retaining the relative `/api` fallback; its test covers the deployed Render base URL.

### Key Decisions
- Preserve the requested split deployment: Vercel hosts the frontend, Render hosts the API, and the API connects to hosted PostgreSQL; no proxy or API changes are needed.
- Treat `VITE_API_BASE_URL` as a complete URL ending in `/api`, matching the README and avoiding duplicate path segments.
- Keep secrets in provider environment settings; only public service URLs and the CORS origin belong in frontend/runtime configuration.

### Proposed Changes
- Make the backend honor Render's `PORT` while retaining `8080` as its local fallback.
- Make the Axios client use the full `VITE_API_BASE_URL`, retaining relative `/api` when the variable is absent.
- Configure Render's `backend` root, build/start commands, JDBC database URL and credentials, JWT secret, and later the exact Vercel origin as `APP_CORS_ORIGIN`.
- Configure Vercel's `frontend` root and its build-time API URL; redeploy after setting the production environment variable.

### Architecture Diagram
The browser loads the static app from Vercel and makes HTTPS API requests directly to Render; Render connects to the hosted PostgreSQL database.

```mermaid
graph LR
Browser --> VercelFrontend
Browser -->|HTTPS API calls| RenderBackend
RenderBackend --> HostedPostgreSQL
```

### File Structure
- Update `backend/src/main/resources/application.properties` to bind to Render's `PORT` with a local `8080` fallback; add a focused test under `backend/src/test/java/com/incubyte/booking/` for the property behavior.
- Update `frontend/src/api/client.js` and its existing `frontend/src/api/client.test.js` to use the full `VITE_API_BASE_URL`, including `/api`.
- Configure Render and Vercel project roots and environment variables in their dashboards; do not add provider credentials or secret files to the repository.

### Risks
- Render's database connection string must be supplied in JDBC format accepted by the PostgreSQL driver; do not paste a provider's `postgres://` URL unchanged if it is not JDBC-compatible.
- Vercel build-time environment changes require a new frontend deployment; CORS changes require a backend redeploy.
- Keep the signing secret and database credentials in provider settings, never in `.env`, source, or committed configuration.
- Use the exact Vercel origin for CORS; a trailing path or mismatched scheme/host will prevent browser requests.

# Testing

### Validation Approach
- Follow the repository's one-test-at-a-time TDD rule for the two configuration changes: first prove the backend resolves `PORT` with a `8080` fallback, then update the property; separately update the Axios client test to prove a full `VITE_API_BASE_URL` ending in `/api` is used as-is.
- Run the focused backend and frontend tests from the repository root, and run the frontend production build after the API client change.
- Before deployment, verify the Render package/start commands produce and launch the expected JAR with the configured environment variables; never expose or commit secret values.
- After deployment, exercise registration, login, event listing, and booking in a browser to verify the Vercel-to-Render CORS and JWT flow.

# Delivery Steps

### Stage 1: Bind the backend to Render's assigned port
The backend listens on Render's injected `PORT` and continues to use port `8080` locally.
- Add one focused failing configuration test proving `PORT` is selected when provided and `8080` remains the fallback.
- Update `backend/src/main/resources/application.properties` with `server.port=${PORT:8080}` and run the focused test green.
- Stop after the green for the user's review/commit, as required by the repository workflow.

### Stage 2: Align the frontend API base URL with Vercel configuration
The Axios client sends requests to the configured full API base URL without duplicating `/api`.
- Update `frontend/src/api/client.test.js` first to expect `VITE_API_BASE_URL=https://<render-url>/api`; run it and show the red result.
- Update `frontend/src/api/client.js` to use that variable as-is and keep `/api` as the local fallback.
- Run the focused API-client test and `npm --prefix frontend run build`; explain the change and stop for review/commit after green.

### Stage 3: Deploy and smoke-test the hosted application
The Vercel site reaches the Render API and a user can register, log in, and book a future event.
- In Render, set the service root to `backend`, build command to `./mvnw clean package -DskipTests`, and start command to `java -jar target/booking-backend-*.jar`.
- Set Render's `BOOKING_DB_URL` to `jdbc:postgresql://ep-holy-bonus-bi55oum3.c-5.ap-southeast-1.aws.neon.tech/neondb?sslmode=require`; set `BOOKING_DB_USERNAME`, `BOOKING_DB_PASSWORD`, and a strong `BOOKING_JWT_SECRET` in provider settings only.
- Deploy the backend at `https://eventra-an-event-ticket-booking-system.onrender.com`; in Vercel, set the project root to `frontend` and `VITE_API_BASE_URL` to `https://eventra-an-event-ticket-booking-system.onrender.com/api`, then deploy and copy the frontend origin.
- Set Render's `APP_CORS_ORIGIN` to the exact Vercel origin (scheme and host only) and redeploy the backend.
- Open the live site, register and log in, create a future event through the admin flow if none exists, then book it and confirm the request succeeds.

### ✓ Step 1: Permit unauthenticated CORS preflight requests
- Add one focused test proving an `OPTIONS` request without a token is not rejected by authorization; run it and capture the red result.
- Enable `.cors(withDefaults())` and permit `HttpMethod.OPTIONS` on `/**` before the remaining authorization rules.
- Run the focused and full backend suites, then mark this step complete.