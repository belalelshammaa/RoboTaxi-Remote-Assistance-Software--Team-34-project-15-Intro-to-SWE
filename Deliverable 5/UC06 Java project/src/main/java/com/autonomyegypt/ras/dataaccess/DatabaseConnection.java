package com.autonomyegypt.ras.dataaccess;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection implements AutoCloseable {
    public static final String DEFAULT_DB_PATH = "data/ras_uc06.db";

    private final String dbPath;
    private Connection connection;
    private int transactionDepth = 0;

    public DatabaseConnection(String dbPath) {
        this.dbPath = dbPath;
        ensureInitialized();
    }

    public String getDbPath() {
        return dbPath;
    }

    public synchronized Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Path path = Paths.get(dbPath).toAbsolutePath();
                if (path.getParent() != null) {
                    Files.createDirectories(path.getParent());
                }
                connection = DriverManager.getConnection("jdbc:sqlite:" + path);
                try (Statement stmt = connection.createStatement()) {
                    stmt.execute("PRAGMA foreign_keys = ON");
                    stmt.execute("PRAGMA busy_timeout = 5000");
                }
            }
            return connection;
        } catch (Exception ex) {
            throw new RuntimeException("Failed to open SQLite database at " + dbPath, ex);
        }
    }

    public synchronized void inTransaction(Runnable work) {
        Connection conn = getConnection();
        boolean isRoot = transactionDepth == 0;
        transactionDepth++;
        try {
            if (isRoot) {
                conn.setAutoCommit(false);
            }
            work.run();
            if (isRoot) {
                conn.commit();
            }
        } catch (RuntimeException ex) {
            if (isRoot) {
                safeRollback(conn);
            }
            throw ex;
        } catch (Exception ex) {
            if (isRoot) {
                safeRollback(conn);
            }
            throw new RuntimeException("Transaction failed and was rolled back.", ex);
        } finally {
            transactionDepth--;
            if (isRoot) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                    // Connection may already be closed
                }
            }
        }
    }

    private void safeRollback(Connection conn) {
        try {
            conn.rollback();
        } catch (SQLException ignored) {
            // Preserve original exception
        }
    }

    private void ensureInitialized() {
        Connection conn = getConnection();
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS Passenger ("
                    + "passengerId TEXT PRIMARY KEY, "
                    + "fullName TEXT NOT NULL, "
                    + "phone TEXT NOT NULL, "
                    + "preferredLanguage TEXT NOT NULL DEFAULT 'Arabic', "
                    + "accessibilityNeeds TEXT NOT NULL DEFAULT ''"
                    + ")");

            stmt.execute("CREATE TABLE IF NOT EXISTS Vehicle ("
                    + "vehicleId TEXT PRIMARY KEY, "
                    + "model TEXT NOT NULL, "
                    + "status TEXT NOT NULL DEFAULT 'AVAILABLE', "
                    + "odometerKm REAL NOT NULL DEFAULT 0.0, "
                    + "cameraFeeds TEXT NOT NULL DEFAULT ''"
                    + ")");

            stmt.execute("CREATE TABLE IF NOT EXISTS Trip ("
                    + "tripId TEXT PRIMARY KEY, "
                    + "vehicleId TEXT NOT NULL, "
                    + "passengerId TEXT NOT NULL, "
                    + "pickupLocation TEXT NOT NULL, "
                    + "dropoffLocation TEXT NOT NULL, "
                    + "startTime TEXT, "
                    + "endTime TEXT, "
                    + "distanceKm REAL NOT NULL DEFAULT 0.0, "
                    + "fareAmount REAL NOT NULL DEFAULT 0.0, "
                    + "status TEXT NOT NULL DEFAULT 'REQUESTED', "
                    + "accessibleDropoffConfirmed INTEGER NOT NULL DEFAULT 0, "
                    + "audioRecordingConsent INTEGER NOT NULL DEFAULT 0, "
                    + "interruptionReason TEXT NOT NULL DEFAULT '', "
                    + "FOREIGN KEY (vehicleId) REFERENCES Vehicle(vehicleId), "
                    + "FOREIGN KEY (passengerId) REFERENCES Passenger(passengerId)"
                    + ")");

            stmt.execute("CREATE TABLE IF NOT EXISTS AuthorizedOperator ("
                    + "operatorId TEXT PRIMARY KEY, "
                    + "fullName TEXT NOT NULL, "
                    + "email TEXT NOT NULL, "
                    + "role TEXT NOT NULL, "
                    + "status TEXT NOT NULL, "
                    + "availabilityStatus TEXT, "
                    + "hourlyInterventionCount INTEGER NOT NULL DEFAULT 0, "
                    + "continuousWorkMinutes INTEGER NOT NULL DEFAULT 0, "
                    + "supervisionZone TEXT, "
                    + "escalationLevel INTEGER NOT NULL DEFAULT 0"
                    + ")");

            stmt.execute("CREATE TABLE IF NOT EXISTS AssistanceRequest ("
                    + "requestId TEXT PRIMARY KEY, "
                    + "vehicleId TEXT NOT NULL, "
                    + "tripId TEXT, "
                    + "operatorId TEXT, "
                    + "problemType TEXT NOT NULL, "
                    + "priorityLevel TEXT NOT NULL, "
                    + "confidenceScore REAL NOT NULL DEFAULT 0.0, "
                    + "raisedAt TEXT NOT NULL, "
                    + "assignedAt TEXT, "
                    + "resolvedAt TEXT, "
                    + "status TEXT NOT NULL DEFAULT 'PENDING', "
                    + "isDangerousStop INTEGER NOT NULL DEFAULT 0, "
                    + "videoDelayMs INTEGER NOT NULL DEFAULT 0, "
                    + "pathDrawingBlocked INTEGER NOT NULL DEFAULT 0, "
                    + "resolutionNotes TEXT NOT NULL DEFAULT '', "
                    + "FOREIGN KEY (vehicleId) REFERENCES Vehicle(vehicleId), "
                    + "FOREIGN KEY (tripId) REFERENCES Trip(tripId), "
                    + "FOREIGN KEY (operatorId) REFERENCES AuthorizedOperator(operatorId)"
                    + ")");

            stmt.execute("CREATE TABLE IF NOT EXISTS Instruction ("
                    + "instructionId TEXT PRIMARY KEY, "
                    + "requestId TEXT NOT NULL, "
                    + "operatorId TEXT NOT NULL, "
                    + "instructionType TEXT NOT NULL, "
                    + "pathData TEXT NOT NULL DEFAULT '', "
                    + "issuedAt TEXT NOT NULL, "
                    + "videoDelayMs INTEGER NOT NULL DEFAULT 0, "
                    + "FOREIGN KEY (requestId) REFERENCES AssistanceRequest(requestId), "
                    + "FOREIGN KEY (operatorId) REFERENCES AuthorizedOperator(operatorId)"
                    + ")");

            stmt.execute("CREATE TABLE IF NOT EXISTS Recording ("
                    + "recordingId TEXT PRIMARY KEY, "
                    + "requestId TEXT NOT NULL, "
                    + "videoStreamUri TEXT NOT NULL, "
                    + "hasCabinAudio INTEGER NOT NULL DEFAULT 0, "
                    + "visibleNoticeDisplayed INTEGER NOT NULL DEFAULT 1, "
                    + "createdAt TEXT NOT NULL, "
                    + "expiryDate TEXT NOT NULL, "
                    + "legalHold INTEGER NOT NULL DEFAULT 0, "
                    + "legalHoldReason TEXT NOT NULL DEFAULT '', "
                    + "isDeleted INTEGER NOT NULL DEFAULT 0, "
                    + "stoppedAt TEXT, "
                    + "FOREIGN KEY (requestId) REFERENCES AssistanceRequest(requestId)"
                    + ")");
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to initialize SQLite schema.", ex);
        }
    }

    public void seedDemoData() {
        inTransaction(() -> {
            execIgnore("INSERT OR IGNORE INTO AuthorizedOperator "
                    + "(operatorId, fullName, email, role, status, availabilityStatus, "
                    + "hourlyInterventionCount, continuousWorkMinutes, supervisionZone, escalationLevel) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    "OP-101", "Karim Adel", "karim.adel@autonomyegypt.eg", "REMOTE_ASSISTANT",
                    "ACTIVE", "AVAILABLE", 3, 45, null, 0);

            execIgnore("INSERT OR IGNORE INTO AuthorizedOperator "
                    + "(operatorId, fullName, email, role, status, availabilityStatus, "
                    + "hourlyInterventionCount, continuousWorkMinutes, supervisionZone, escalationLevel) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    "OP-102", "Mariam Said", "mariam.said@autonomyegypt.eg", "REMOTE_ASSISTANT",
                    "ACTIVE", "BUSY", 2, 30, null, 0);

            execIgnore("INSERT OR IGNORE INTO AuthorizedOperator "
                    + "(operatorId, fullName, email, role, status, availabilityStatus, "
                    + "hourlyInterventionCount, continuousWorkMinutes, supervisionZone, escalationLevel) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    "OP-201", "Nadia Kamel", "nadia.kamel@autonomyegypt.eg", "SHIFT_SUPERVISOR",
                    "ACTIVE", null, 0, 0, "New Cairo", 1);

            execIgnore("INSERT OR IGNORE INTO Passenger "
                    + "(passengerId, fullName, phone, preferredLanguage, accessibilityNeeds) "
                    + "VALUES (?, ?, ?, ?, ?)",
                    "PAS-001", "Salma H.", "+20-100-555-0101", "English",
                    "Wheelchair user: step-free / ramp access required");

            execIgnore("INSERT OR IGNORE INTO Passenger "
                    + "(passengerId, fullName, phone, preferredLanguage, accessibilityNeeds) "
                    + "VALUES (?, ?, ?, ?, ?)",
                    "PAS-002", "Omar S.", "+20-100-555-0102", "Arabic", "");

            String standardFeeds = "FRONT CAM 1: LIVE;LEFT CAM 2: LIVE;RIGHT CAM 3: FEED UNAVAILABLE;REAR CAM 4: LIVE";
            execIgnore("INSERT OR IGNORE INTO Vehicle (vehicleId, model, status, odometerKm, cameraFeeds) "
                    + "VALUES (?, ?, ?, ?, ?)", "RT-042", "Autonomy Gen-3", "IN_SERVICE", 14210.5, standardFeeds);
            execIgnore("INSERT OR IGNORE INTO Vehicle (vehicleId, model, status, odometerKm, cameraFeeds) "
                    + "VALUES (?, ?, ?, ?, ?)", "RT-008", "Autonomy Gen-3", "IN_SERVICE", 9830.0, standardFeeds);
            execIgnore("INSERT OR IGNORE INTO Vehicle (vehicleId, model, status, odometerKm, cameraFeeds) "
                    + "VALUES (?, ?, ?, ?, ?)", "RT-017", "Autonomy Gen-3", "IN_SERVICE", 11450.2, standardFeeds);
            execIgnore("INSERT OR IGNORE INTO Vehicle (vehicleId, model, status, odometerKm, cameraFeeds) "
                    + "VALUES (?, ?, ?, ?, ?)", "RT-029", "Autonomy Gen-3", "IN_SERVICE", 6210.0, standardFeeds);

            execIgnore("INSERT OR IGNORE INTO Trip "
                    + "(tripId, vehicleId, passengerId, pickupLocation, dropoffLocation, startTime, endTime, "
                    + "distanceKm, fareAmount, status, accessibleDropoffConfirmed, audioRecordingConsent, interruptionReason) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    "TRP-88210", "RT-017", "PAS-001", "AUC Gate 4, New Cairo", "Cairo Festival City Mall",
                    "2026-12-26T13:55:00", null, 6.4, 145.0, "IN_PROGRESS", 0, 1, "");

            execIgnore("INSERT OR IGNORE INTO Trip "
                    + "(tripId, vehicleId, passengerId, pickupLocation, dropoffLocation, startTime, endTime, "
                    + "distanceKm, fareAmount, status, accessibleDropoffConfirmed, audioRecordingConsent, interruptionReason) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    "TRP-88236", "RT-008", "PAS-002", "90th St North, New Cairo", "Rehab Gate 6",
                    "2026-12-26T14:02:00", null, 4.1, 96.0, "IN_PROGRESS", 0, 0, "");

            execIgnore("INSERT OR IGNORE INTO AssistanceRequest "
                    + "(requestId, vehicleId, tripId, operatorId, problemType, priorityLevel, confidenceScore, "
                    + "raisedAt, assignedAt, resolvedAt, status, isDangerousStop, videoDelayMs, pathDrawingBlocked, resolutionNotes) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    "REQ-24115", "RT-042", null, null, "DANGEROUS_STOP", "P1_DANGEROUS", 0.31,
                    "2026-12-26T14:19:10", null, null, "PENDING", 1, 190, 0, "");

            execIgnore("INSERT OR IGNORE INTO AssistanceRequest "
                    + "(requestId, vehicleId, tripId, operatorId, problemType, priorityLevel, confidenceScore, "
                    + "raisedAt, assignedAt, resolvedAt, status, isDangerousStop, videoDelayMs, pathDrawingBlocked, resolutionNotes) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    "REQ-24116", "RT-008", "TRP-88236", "OP-102", "PASSENGER_SAFETY", "P2_SAFETY", 0.48,
                    "2026-12-26T14:20:05", "2026-12-26T14:20:20", null, "ASSIGNED", 0, 210, 0, "");

            execIgnore("INSERT OR IGNORE INTO AssistanceRequest "
                    + "(requestId, vehicleId, tripId, operatorId, problemType, priorityLevel, confidenceScore, "
                    + "raisedAt, assignedAt, resolvedAt, status, isDangerousStop, videoDelayMs, pathDrawingBlocked, resolutionNotes) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    "REQ-24117", "RT-017", "TRP-88210", "OP-101", "BLOCKED_TRAFFIC", "P3_BLOCKED", 0.62,
                    "2026-12-26T14:21:00", "2026-12-26T14:21:12", null, "ASSIGNED", 0, 180, 0, "");

            execIgnore("INSERT OR IGNORE INTO AssistanceRequest "
                    + "(requestId, vehicleId, tripId, operatorId, problemType, priorityLevel, confidenceScore, "
                    + "raisedAt, assignedAt, resolvedAt, status, isDangerousStop, videoDelayMs, pathDrawingBlocked, resolutionNotes) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    "REQ-24118", "RT-029", null, null, "COMFORT", "P4_COMFORT", 0.79,
                    "2026-12-26T14:22:30", null, null, "PENDING", 0, 150, 0, "");

            execIgnore("INSERT OR IGNORE INTO Recording "
                    + "(recordingId, requestId, videoStreamUri, hasCabinAudio, visibleNoticeDisplayed, "
                    + "createdAt, expiryDate, legalHold, legalHoldReason, isDeleted, stoppedAt) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    "REC-5120", "REQ-24117", "rtsp://fleet.autonomyegypt.eg/rt-017/req-24117",
                    1, 1, "2026-12-26T14:21:13", "2027-01-25T14:21:13", 0, "", 0, null);
        });
    }

    private void execIgnore(String sql, Object... params) {
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Failed seeding demo data: " + sql, ex);
        }
    }

    @Override
    public synchronized void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {
                // Closing best effort
            }
            connection = null;
        }
    }
}
