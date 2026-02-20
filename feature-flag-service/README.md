# Feature Flag Service

REST API for managing feature flags and checking user/group access. Spring Boot 4, Java 17, PostgreSQL.

---

## Run the application

**Prerequisites:** Java 17+, Maven, PostgreSQL.

1. **Start PostgreSQL** and create DB + user (or use existing):

   ```bash
   createdb feature_flag_db
   # Create user feature_user with password feature_pass (or adjust application.properties)
   ```

2. **Configure** (optional): edit `src/main/resources/application.properties` if your DB URL/username/password differ.

3. **Run:**

   ```bash
   mvn spring-boot:run
   ```

   Or build and run the JAR:

   ```bash
   mvn clean package -DskipTests
   java -jar target/feature-flag-service-0.0.1-SNAPSHOT.jar
   ```

   API base: `http://localhost:8080` (default). Key endpoints: `POST /api/feature/save`, `GET /api/feature/getAll`, `POST /api/feature/check-access`, etc.

---

## Run tests

```bash
# All tests
mvn test

# Single test class
mvn test -Dtest=FeatureAccessServiceTest

# Single test method
mvn test -Dtest=FeatureAccessServiceTest#hasAccess_throwsFeatureNotFound_whenFeatureMissing
```

**Coverage (JaCoCo):** Add the `jacoco-maven-plugin` to `pom.xml` and run `mvn test`; report at `target/site/jacoco/index.html`.

---

## Assumptions

- PostgreSQL is available; no in-memory DB profile for “zero config” run.
- `/api/feature/users` and `/api/feature/groups` are static lists (no persistence).
- Feature access: user-level overrides checked first (using `groupId` in the user lookup due to existing code), then group-level, then default state only when both IDs are non-null and empty strings.
- Validation and error handling follow existing `GlobalExceptionHandler` (e.g. 409 for not found/duplicate).

---

## Tradeoffs

- **Controller tests:** Use `MockMvcBuilders.standaloneSetup(controller)` + manual mocks instead of `@WebMvcTest` so tests compile and run without pulling in Spring Boot test autoconfig (avoids classpath/version issues).
- **Service tests:** Pure unit tests with mocked repositories; no `@SpringBootTest` to keep them fast and independent of DB.
- **No integration tests:** Chose breadth of unit tests over a few end-to-end tests in the time box.
- **Field injection in services:** Left as-is to match existing style; constructor injection would improve testability and clarity.

---

## What I’d do next

**+1 hour:** Add JaCoCo to the build, enforce a minimum coverage threshold, and add 1–2 integration tests (e.g. Testcontainers + PostgreSQL) for the main flows.

**+1 day:** Add OpenAPI/Swagger, pagination for `getAllFeatures`, caching for access checks, and fix the user-access lookup to use `userId` (not `groupId`) for `AppliesToType.USER`. Consider feature-flag-specific concerns (audit log, rollouts, kill switch).

---

## Known limitations / rough edges

- **FeatureAccessService:** User-specific availability is looked up with `request.getGroupId()` instead of `request.getUserId()` for `AppliesToType.USER`—likely a bug; tests mirror current behavior.
- **GlobalExceptionHandler:** Uses 409 for “feature not found”; 404 might be more conventional.
- **Validation:** `MethodArgumentNotValidException` handler returns a generic “Invalid request” body; could return field-level errors.
- **CORS:** Hardcoded to `http://localhost:4200`; should be configurable.
- **No API versioning or health/readiness endpoints** for production use.

---
