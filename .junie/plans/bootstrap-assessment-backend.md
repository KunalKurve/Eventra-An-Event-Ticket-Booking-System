---
sessionId: session-261212-224149-128h
---

# Requirements

### Overview & Goals
Re-home the existing Spring starter into `backend/` and prepare the requested root-level assessment support files, without generating a new project or editing Java sources.

### Scope
- Move the existing `pom.xml`, Maven wrapper scripts, `.mvn/`, and `src/` into `backend/` using `git mv`.
- Configure the Maven project as Spring Boot `3.3`, Java `21`, artifact `booking-backend`, with the requested web, JPA, security, validation, PostgreSQL, JJWT, H2-test, and JaCoCo components.
- Add root `docker-compose.yml`, extend root `.gitignore`, create the requested README skeleton, and create `prompts/README.md` listing the actual AI tool/session details available.
- Run `cd backend && ./mvnw -q test`, report its output, and show the final file tree.

### Constraints & Acceptance
- Do not create `frontend/` in this pass; frontend setup remains deferred.
- Do not modify Java source files or tests, create feature code, or commit.
- Do not leave a root `pom.xml`; keep root-level support files at the root.
- README contains the requested headings, including `Setup (frontend)`, with its scaffold status accurately described as deferred.
- Do not invent AI session identifiers or history; record only details that can be verified.

### Pre-existing Repository State
Before any moves, disclose the current Git status: staged additions are `.gitattributes`, `.gitignore`, `.mvn/wrapper/maven-wrapper.properties`, `mvnw`, `mvnw.cmd`, `src/main/resources/application.properties`; staged additions with additional unstaged edits are `AGENTS.md`, `pom.xml`, `src/main/java/dev/kunal/tixly/TixlyApplication.java`, and `src/test/java/dev/kunal/tixly/TixlyApplicationTests.java`. No untracked paths were reported. Since these are staged additions rather than committed files, Git can preserve pending content through the move, but there is no committed history for those files to carry forward.

# Technical Design

### Current Implementation
- Root `pom.xml` uses Spring Boot `4.2.0`, Java `17`, and currently declares WebMVC and test dependencies.
- `src/main/java/dev/kunal/tixly/TixlyApplication.java` is the current application entry point; `src/test/java/dev/kunal/tixly/TixlyApplicationTests.java` contains the existing context-load test.
- Root `.gitignore` already excludes `target/` and IDE/build artifacts. Root `README.md`, `docker-compose.yml`, `prompts/`, and `.junie/` do not currently exist; `.junie/AGENTS.md` was therefore unavailable, and root `AGENTS.md` supplied the project conventions.

### Key Decisions
- Use `git mv` to relocate the existing Maven project instead of copying or regenerating it, preserving the current staged/worktree contents.
- Keep Java files unchanged in this pass. Consequently the package remains `dev.kunal.tixly` and the entry point remains `TixlyApplication`; moving to `com.incubyte.booking` / `BookingApplication` is deferred because it would require Java-source edits.
- Follow the explicitly requested Spring Boot stack and repository `AGENTS.md`; no frontend project is created yet.

### Proposed Changes
- Relocate `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/`, and `src/` under `backend/`; leave `.gitattributes`, `AGENTS.md`, and root support files at repository root.
- Update `backend/pom.xml` project coordinates/name, Spring Boot and Java versions, requested dependencies, and JaCoCo configuration. Dependency purposes: Web for REST endpoints; Data JPA and PostgreSQL for persistence; Security and JJWT for authentication groundwork; Validation for request constraints; H2 for isolated tests; JaCoCo for coverage reporting.
- Add root `docker-compose.yml` for PostgreSQL 16 with database/user/password `booking`, port `5432`, and a named volume.
- Extend root `.gitignore` for backend build output, frontend `node_modules/` and `dist/`, `.env`, while retaining existing ignore rules.
- Add README sections exactly as requested and a `prompts/README.md` documenting only verifiable tools/session references; do not fabricate exported chat history.

### File Structure
- Move: `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/`, `src/` → `backend/`.
- Add at root: `docker-compose.yml`, `README.md`, and `prompts/README.md`.
- Update at root: `.gitignore`.
- Leave at root: `.gitattributes`, `AGENTS.md`; `.junie/` is absent and will not be created by this plan.
- `frontend/` is intentionally absent until a later task.

# Testing

### Validation Approach
- Run the existing Maven test suite from the relocated module using the requested command: `cd backend && ./mvnw -q test`; show the actual command output without changing Java sources to address failures.
- Confirm `backend/` contains the relocated Maven project and that no root `pom.xml` remains.
- Inspect the final file tree to verify requested root files exist and `frontend/` has not been created.

# Delivery Steps

### ✓ Step 1: Rehome the existing Maven project
The existing Maven build and Java tree reside under `backend/` with their contents preserved.
- Before changing paths, report the pre-existing staged/unstaged file list and confirm the current status has no untracked paths.
- Use `git mv` for `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/`, and `src/`; do not copy, regenerate, or edit Java source/test files.
- Keep `.gitattributes`, `AGENTS.md`, and root-level support files at the repository root; do not create `frontend/`.

### ✓ Step 2: Configure and verify the backend build
`backend/pom.xml` declares the requested Spring Boot 3.3/Java 21 assessment scaffold and the relocated existing test suite is checked.
- Set artifact ID to `booking-backend` and update the project name and Maven properties.
- Configure Spring Web, Spring Data JPA, Spring Security, Bean Validation, PostgreSQL, JJWT, H2 in test scope, and JaCoCo, with dependency purposes documented in the project plan.
- Leave all Java files unchanged; do not add feature code or tests.
- Run `cd backend && ./mvnw -q test` and report the actual output.

### ✓ Step 3: Add root assessment support files
The repository root contains the PostgreSQL compose setup, updated ignore rules, requested README skeleton, and prompts index without a frontend scaffold.
- Add `docker-compose.yml` for PostgreSQL 16, database/user/password `booking`, port `5432`, and a named volume.
- Extend `.gitignore` for backend build output, `frontend/node_modules/`, `frontend/dist/`, and `.env` while retaining existing rules.
- Create `README.md` with the requested headings and accurately label frontend setup as deferred.
- Create `prompts/README.md` listing only verifiable tools and session references; do not fabricate session IDs or chat exports.
- Show the final file tree and confirm there is no root `pom.xml` and no `frontend/` directory.