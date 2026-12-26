# RAS Console: UC18 Handle Interrupted Trip

Team 34, C-SW312. Java 21 or newer, JavaFX and SQLite. The database file is created on the first run, so nothing has to be installed.

## Run

Open the folder in IntelliJ IDEA as a Maven project and run `ras.Main`, or use a terminal:

    mvn javafx:run        starts the console
    mvn test              runs the 11 tests on a temporary database

The data is saved in `data/ras.db`. Delete this file to go back to the demo data.

## Demo data

| Trip | Request | What it shows |
|---|---|---|
| TRP-88210 | REQ-24117 | Passenger needs wheelchair access. Three checks, refund of 145 EGP, RT-034 arrives in 4 minutes, evidence can be linked to INC-073. |
| TRP-88236 | REQ-24121 | Arabic passenger, one check, no car close enough, so the case goes to Customer Experience as CX-88236. |

RT-022 is closer to TRP-88210 than RT-034, but it has no wheelchair access and is skipped.

## Layers

| Package | Classes |
|---|---|
| `ras.view` | InterruptedTripWindow, InCarDisplayWindow (Ui, StopMap and RasApplication only draw and start the screens) |
| `ras.domain` | InterruptedTripHandler (controller), Trip, AssistanceRequest, Passenger, Vehicle, Refund, MapLocation, SafetyIncident, Recording |
| `ras.dataaccess` | One DA class per entity, BaseDA (shared JDBC code), DatabaseConnection (connection and transactions) |

The tables are in `src/main/resources/db/schema.sql` and the demo rows in `seed.sql`.
