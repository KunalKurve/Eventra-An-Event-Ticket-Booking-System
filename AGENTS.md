# Project guidelines — Event Ticket Booking System

## Stack
- Backend: Spring Boot 3.3, Java 21, Maven, Spring Web, Spring Security + JJWT,
  Spring Data JPA, PostgreSQL (docker-compose), Bean Validation, JaCoCo.
- Frontend: Vite, React 18, Tailwind CSS, React Router, axios.
- Tests: JUnit 5, Mockito, MockMvc.

## Non-negotiable working rules
1. TDD. Write ONE failing test, run it, show the failure, then implement.
   Never write a test and its implementation in the same step.
2. Business rules live in the service layer only. Controllers do validation,
   mapping and HTTP status codes — nothing else.
3. Money uses BigDecimal. Never double or float.
4. Every error returns one JSON shape:
   { "timestamp", "status", "error", "message", "path" } via @RestControllerAdvice.
   Business-rule violations must carry a human-readable message.
5. Never run `git add -A` or `git add .`. Stage explicit paths.
6. Never commit `.env`, `target/`, `node_modules/`, `.idea/`.
7. Do not modify files outside the module I named in the prompt.
8. Do not add a dependency without telling me why in one line.
9. After each green test, stop and let me commit. Do not continue to the next
   test without me asking.
10. If you are unsure about a requirement, ask me instead of assuming.
11. Always run commands from the repository root. Never create or reference a
    path starting with `backend/` while inside `backend/`.
12. After every green test, explain in simple words what the code does and name
    any new Spring concept used, including a concept to look up.
13. Never start the next test until the explanation for the previous green test
    has been given.
14. Write the simplest code that passes the test; plain loops and if statements
    are fine, and avoid streams, lambdas, and clever one-liners.

## Conventions
- Packages: com.incubyte.booking.{domain,repository,service,web,security,exception}
- DTOs are Java records named XxxRequest / XxxResponse.
- Service methods are transactional where they change state.
- Test names: methodName_condition_expectedResult.