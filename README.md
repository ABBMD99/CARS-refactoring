# Abdelilah BAAMOUDI

## Centralized Accident Report System (CARS) — Refactoring

[![CI](https://github.com/ABBMD99/CARS-refactoring/actions/workflows/ci.yml/badge.svg)](https://github.com/ABBMD99/CARS-refactoring/actions/workflows/ci.yml)

This repository documents the software engineering coursework on refactoring a legacy Java accident
reporting system into a tested, layered multi-module application. The full report (audit, design,
tests and evidence) is delivered separately as a PDF.

### What the system does

A witness reports an accident in a desktop form (patient, injured body parts, severity).
The routing server assigns each new report to a hospital (the requested one if it has space,
otherwise the first hospital with space). Each hospital follows its patients on a dashboard.
The same reports can also be submitted and followed through a REST API.

### Modules

| Module | Role |
|---|---|
| `cars-parent` | Root POM: Java 17, dependency and plugin versions, coverage, integration tests |
| `cars-common` | Domain model (`Accident`, `Hospital`), enums, triage rule, MongoDB mapping (`persistence`) |
| `cars-client` | JavaFX reporting form |
| `cars-server` | Routing service (polls new reports, admits each patient in a MongoDB transaction) |
| `cars-hospital` | JavaFX hospital dashboard (`--hospital=HOSPITAL3`, default HOSPITAL5) |
| `cars-api` | REST API (JDK HTTP server + Jackson) |

### Tech stack

- **Java** 17 (LTS), **Maven** (wrapper included)
- **GUI**: OpenJFX 17 + JFoenix
- **Database**: MongoDB 7 (`mongodb-driver-sync` 4.11.1), single-node replica set for transactions
- **Tests**: JUnit 5, Mockito, Testcontainers (real MongoDB in Docker), JaCoCo coverage, Locust load test
- **Delivery**: Docker, Docker Compose, GitHub Actions

### Build and test

Only a JDK 17 is required (and Docker for the integration tests, which are skipped without it):

```powershell
.\mvnw.cmd -B verify
```

On Linux/macOS use `./mvnw -B verify`. Unit tests (`*Test`) run with Surefire, integration tests
(`*IT`) with Failsafe. Coverage reports: `<module>/target/site/jacoco/index.html`.

### Run

1. Start the back end (MongoDB + routing server + REST API):

   ```powershell
   docker compose up -d --build
   ```

2. Start the desktop applications on the host (they connect to `mongodb://localhost:27017`):

   ```powershell
   .\mvnw.cmd -B -q install -DskipTests
   .\mvnw.cmd -pl cars-client javafx:run
   .\mvnw.cmd -pl cars-hospital javafx:run "-Djavafx.args=--hospital=HOSPITAL1"
   ```

3. Use the API:

   ```powershell
   curl.exe http://localhost:8080/health
   curl.exe -X POST http://localhost:8080/accidents -H "Content-Type: application/json" -d '{\"patientName\":\"Amina\",\"severity\":2,\"injuries\":[\"HEAD\"]}'
   curl.exe http://localhost:8080/accidents/<id>
   curl.exe http://localhost:8080/hospitals/HOSPITAL3/patients
   ```

4. End-to-end smoke test of the running stack, and stop:

   ```powershell
   bash scripts/smoke-test.sh
   docker compose down
   ```

| Variable | Used by | Default |
|---|---|---|
| `CARS_MONGODB_URI` | all | `mongodb://localhost:27017` |
| `CARS_POLL_INTERVAL_MS` | server | `3000` |
| `CARS_API_PORT` | API | `8080` |
| `CARS_HOSPITAL` | dashboard | `HOSPITAL5` |
