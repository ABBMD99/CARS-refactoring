# Abdelilah BAAMOUDI

## Centralized Accident Report System (CARS) — Refactoring

[![CI](https://github.com/ABBMD99/CARS-refactoring/actions/workflows/ci.yml/badge.svg)](https://github.com/ABBMD99/CARS-refactoring/actions/workflows/ci.yml)

This repository documents the software engineering coursework on refactoring a legacy Java accident reporting system into a modern, enterprise-grade multi-module application adhering to clean architecture and SOLID principles.

### Architecture & Modules

The system is organized into a Maven multi-module architecture running on **Java 17**:

- `cars-parent` — Root POM orchestrating build plugins, Java 17 configuration, and centralized dependency management.
- `cars-common` — Shared library containing pure domain models (`Accident`, `Hospital`, `HospitalReport`) and enums (`HospitalName`, `Injuries`, `Sex`, `Severity`).
- `cars-client` — JavaFX 17 desktop application allowing users to report accidents with interactive injury mapping and submit them to MongoDB.
- `cars-server` — Backend service running an active monitoring loop that processes incoming accident reports and dispatches patients to hospitals based on available capacity.
- `cars-hospital` — JavaFX 17 hospital dashboard displaying real-time patient queues, triage severity metrics, and patient details.

### Package Namespace

Migrated from legacy `net.prosavage.*` to `com.abbmd99.cars`:
- `com.abbmd99.cars.common`
- `com.abbmd99.cars.client`
- `com.abbmd99.cars.server`
- `com.abbmd99.cars.hospital`

### Tech Stack
- **Java**: 17 (LTS)
- **Build Tool**: Apache Maven
- **GUI Framework**: OpenJFX (JavaFX 17) + JFoenix Material Design
- **Database**: MongoDB (Modern `mongodb-driver-sync` 4.11.1)
- **Testing**: JUnit 5 (Jupiter) & Mockito, JaCoCo coverage
- **CI**: GitHub Actions (`.github/workflows/ci.yml`)

### Build and test

Only a JDK 17 is required: the Maven Wrapper downloads the right Maven version.

```powershell
.\mvnw.cmd -B verify
```

On Linux/macOS use `./mvnw -B verify`. Coverage reports are written to
`<module>/target/site/jacoco/index.html`.
