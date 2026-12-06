# CARS: Centralized Accident Report System (refactored)

[![CI](https://github.com/ABBMD99/CARS-refactoring/actions/workflows/ci.yml/badge.svg)](https://github.com/ABBMD99/CARS-refactoring/actions/workflows/ci.yml)

Author: Abdelilah BAAMOUDI

## Overview

CARS sends accident victims to a hospital that still has room.

1. A witness fills in a report in a desktop form: patient name, injured body parts, severity.
2. The routing server picks up every new report and assigns the patient to the requested hospital,
   or to the first hospital with free space.
3. Each hospital follows its patients on a dashboard.

Reports can also be sent and followed through a REST API.

This repository is the refactored version of an old student project (one large `Main`, no tests,
database code everywhere). The refactoring added:

- a layered design: the routing rule, the services and the MongoDB code are separate classes
  behind interfaces;
- 191 automated tests (unit and integration); every bug fix started with a failing test;
- fixes for 8 bugs found in the original code;
- Docker images, Docker Compose and a CI pipeline on GitHub Actions;
- a REST API.

The full refactoring report (code smells, UML diagrams, SOLID, design patterns, tests) is handed in
separately as a PDF.

## Architecture

```mermaid
flowchart LR
    client["cars-client<br/>JavaFX form"] -->|saves a new report| db[("MongoDB")]
    api["cars-api<br/>REST API"] -->|saves a new report| db
    server["cars-server<br/>routing service"] <-->|reads new reports,<br/>admits the patient| db
    dashboard["cars-hospital<br/>JavaFX dashboard"] -->|reads its patients| db
```

| Module | What it contains |
|---|---|
| `cars-common` | Shared model (`Accident`, `Hospital`), enums, triage rule, MongoDB mapping |
| `cars-client` | JavaFX reporting form |
| `cars-server` | Routing service: polls new reports and admits each patient in one MongoDB transaction |
| `cars-hospital` | JavaFX dashboard of one hospital |
| `cars-api` | REST API (JDK HTTP server + Jackson) |

Tech stack: Java 17, Maven (wrapper included), JavaFX 17, MongoDB 7, JUnit 5, Mockito,
Testcontainers, JaCoCo, Docker, GitHub Actions.

## Requirements

- JDK 17
- Docker Desktop (for the integration tests and to run the back end)
- Git Bash on Windows, only for the smoke test script

Maven does not need to be installed: use `mvnw` / `mvnw.cmd`.

## REST API

The API runs on `http://localhost:8080`.

| Method | Path | Result |
|---|---|---|
| GET | `/health` | `200 {"status":"ok"}` |
| POST | `/accidents` | `201` with the new id, `400` for malformed JSON, `422` for invalid data |
| GET | `/accidents/{id}` | `200` with the status and the assigned hospital, `404` if unknown |
| GET | `/hospitals/{name}/patients` | `200` with the occupancy and the patients, `404` if unknown |

Example in PowerShell:

```powershell
$report = '{"patientName":"Amina","severity":2,"sex":"FEMALE","injuries":["HEAD"],"description":"bike accident"}'
$created = Invoke-RestMethod -Method Post -Uri http://localhost:8080/accidents -ContentType application/json -Body $report
Invoke-RestMethod http://localhost:8080/accidents/$($created.id)
Invoke-RestMethod http://localhost:8080/hospitals/HOSPITAL1/patients
```

`severity` is 0 to 3, `sex` is `MALE`, `FEMALE` or `OTHER`, and the injuries are `HEAD`, `CHEST`,
`LEFT_ARM`, `RIGHT_ARM`, `TORSO`, `LEFT_LEG` or `RIGHT_LEG`. The server assigns a hospital within
a few seconds; until then `assignedHospital` is `null`.

## Tests

| Command | What runs |
|---|---|
| `.\mvnw.cmd -B test` | Unit tests only (no database needed) |
| `.\mvnw.cmd -B verify` | Unit tests and integration tests against MongoDB in Docker |
| `bash scripts/smoke-test.sh` | End-to-end test of the running Docker stack |

Coverage reports are written to `<module>/target/site/jacoco/index.html`.

Load test with [Locust](https://locust.io), while the stack is running:

```powershell
pip install locust
locust -f load-test/locustfile.py --headless -u 20 -r 5 -t 30s --host http://localhost:8080
```

## Configuration

| Variable | Used by | Default |
|---|---|---|
| `CARS_MONGODB_URI` | all modules | `mongodb://localhost:27017` |
| `CARS_POLL_INTERVAL_MS` | server | `3000` |
| `CARS_API_PORT` | API | `8080` |
| `CARS_HOSPITAL` | dashboard | `HOSPITAL5` |

The server needs MongoDB as a replica set, because a patient is admitted in a transaction.
Docker Compose already starts MongoDB this way.

