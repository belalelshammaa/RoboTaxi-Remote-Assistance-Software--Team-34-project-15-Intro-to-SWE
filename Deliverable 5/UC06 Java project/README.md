# AutonomyEgypt RAS - UC06: Provide Vehicle Guidance

Three-layered **Java 11 + JavaFX + SQLite JDBC** implementation of **UC06: Provide Vehicle Guidance** for Intro to SWE Deliverable #5 (Team 34, Belal Elshammaa, 24-101461).

## Architecture

- **Domain layer** (`com.autonomyegypt.ras.domain`): Pure business entities, enums, and DTOs. Strictly zero imports from `java.sql`, `dataaccess`, `javafx`, or `view`.
- **Data access layer** (`com.autonomyegypt.ras.dataaccess`): SQLite JDBC persistence with `PRAGMA foreign_keys = ON`, parameterized prepared statements, transaction management (`inTransaction`), and idempotent demo seeding (`seedDemoData`).
- **Controller layer** (`com.autonomyegypt.ras.controller`): `VehicleGuidanceHandler` coordinates authorization (Assumption 1), recording consent/notice compliance, 500 ms video latency lockout (UC17/E17), 3-point accessible drop-off checks (Assumption 4), non-driving instruction dispatch, and atomic request resolution.
- **View layer** (`com.autonomyegypt.ras.view`): JavaFX Dark Ops UI implementing Deliverable 4 screens M1 (`AssistanceQueueWindow`), M2 (`VehicleGuidanceWindow`), the mirrored `InCarDisplayWindow`, and the simulated `VehicleInterface`. Strictly zero imports from `java.sql`, `sqlite`, or `dataaccess`.

## Project Structure

- `src/main/java/com/autonomyegypt/ras/domain/` - Entities, enums, and DTOs
- `src/main/java/com/autonomyegypt/ras/dataaccess/` - `DatabaseConnection`, `BaseDA`, and `*DA` classes
- `src/main/java/com/autonomyegypt/ras/controller/` - `VehicleGuidanceHandler`
- `src/main/java/com/autonomyegypt/ras/view/` - JavaFX UI windows, `RasUc06App`, and `Uc06ScreenshotCapture`
- `src/test/java/com/autonomyegypt/ras/` - 14 JUnit 5 tests (`VehicleGuidanceHandlerTest`) and `DemoRunVerifier`
- `lib/` - JavaFX 11.0.2, SQLite JDBC 3.46.0.0, SLF4J 1.7.36, and JUnit 5 standalone jars

## Prerequisites

- JDK 11 (`C:\Program Files\Java\jdk-11.0.30`)

## Commands (PowerShell)

```powershell
.\compile.ps1
.\test.ps1
.\run.ps1
```

## Screenshot Capture

```powershell
$java = "C:\Program Files\Java\jdk-11.0.30\bin\java.exe"
$fx = "lib\javafx-base-11.0.2-win.jar;lib\javafx-graphics-11.0.2-win.jar;lib\javafx-controls-11.0.2-win.jar"
$cp = "out\main;lib\sqlite-jdbc-3.46.0.0.jar;lib\slf4j-api-1.7.36.jar;lib\slf4j-nop-1.7.36.jar"
& $java --module-path $fx --add-modules javafx.controls,javafx.graphics -cp $cp com.autonomyegypt.ras.view.Uc06ScreenshotCapture "..\screenshots"
```
