package com.autonomyegypt.ras;

import com.autonomyegypt.ras.controller.VehicleGuidanceHandler;
import com.autonomyegypt.ras.dataaccess.DatabaseConnection;
import com.autonomyegypt.ras.domain.InstructionType;
import com.autonomyegypt.ras.view.VehicleInterface;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Runs the real REQ-24117 flow on a clean seeded SQLite DB and prints exact
 * before/after row snapshots for Table 8.2.2 in the Deliverable 5 report.
 */
public class DemoRunVerifier {
    public static void main(String[] args) throws Exception {
        Path tempDb = Files.createTempFile("ras_uc06_verify_", ".db");
        try (DatabaseConnection db = new DatabaseConnection(tempDb.toString())) {
            db.seedDemoData();
            VehicleGuidanceHandler handler = new VehicleGuidanceHandler(db, new VehicleInterface());

            System.out.println("=== BEFORE RUN ===");
            dumpState(db);

            handler.openAssistanceRequest("REQ-24117", "OP-101");
            handler.confirmDropoffSuitability("REQ-24117", "Gate 3, South 90th St", true, true, true);
            handler.submitInstruction("REQ-24117", "OP-101", InstructionType.CONFIRM_PATH, "lane:center-left-clear");
            handler.resolveRequest("REQ-24117", "OP-101", "Obstacle cleared safely; vehicle resumed route.");

            System.out.println("=== AFTER RUN ===");
            dumpState(db);
        } finally {
            Files.deleteIfExists(tempDb);
        }
    }

    private static void dumpState(DatabaseConnection db) throws Exception {
        try (Statement stmt = db.getConnection().createStatement()) {
            try (ResultSet rs = stmt.executeQuery(
                    "SELECT requestId, status, operatorId, videoDelayMs, pathDrawingBlocked, resolvedAt, resolutionNotes "
                            + "FROM AssistanceRequest WHERE requestId = 'REQ-24117'")) {
                if (rs.next()) {
                    System.out.printf("AssistanceRequest: id=%s status=%s op=%s delay=%d blocked=%d resolvedAt=%s notes=%s%n",
                            rs.getString("requestId"), rs.getString("status"), rs.getString("operatorId"),
                            rs.getInt("videoDelayMs"), rs.getInt("pathDrawingBlocked"),
                            rs.getString("resolvedAt"), rs.getString("resolutionNotes"));
                }
            }
            try (ResultSet rs = stmt.executeQuery(
                    "SELECT instructionId, operatorId, instructionType, pathData, videoDelayMs, issuedAt "
                            + "FROM Instruction WHERE requestId = 'REQ-24117'")) {
                boolean any = false;
                while (rs.next()) {
                    any = true;
                    System.out.printf("Instruction: id=%s op=%s type=%s path=%s delay=%d issuedAt=%s%n",
                            rs.getString("instructionId"), rs.getString("operatorId"),
                            rs.getString("instructionType"), rs.getString("pathData"),
                            rs.getInt("videoDelayMs"), rs.getString("issuedAt"));
                }
                if (!any) {
                    System.out.println("Instruction: <no rows>");
                }
            }
            try (ResultSet rs = stmt.executeQuery(
                    "SELECT recordingId, hasCabinAudio, visibleNoticeDisplayed, stoppedAt "
                            + "FROM Recording WHERE requestId = 'REQ-24117'")) {
                if (rs.next()) {
                    System.out.printf("Recording: id=%s hasCabinAudio=%d visibleNotice=%d stoppedAt=%s%n",
                            rs.getString("recordingId"), rs.getInt("hasCabinAudio"),
                            rs.getInt("visibleNoticeDisplayed"), rs.getString("stoppedAt"));
                }
            }
            try (ResultSet rs = stmt.executeQuery(
                    "SELECT tripId, dropoffLocation, accessibleDropoffConfirmed, status "
                            + "FROM Trip WHERE tripId = 'TRP-88210'")) {
                if (rs.next()) {
                    System.out.printf("Trip: id=%s dropoff=%s accessibleConfirmed=%d status=%s%n",
                            rs.getString("tripId"), rs.getString("dropoffLocation"),
                            rs.getInt("accessibleDropoffConfirmed"), rs.getString("status"));
                }
            }
            try (ResultSet rs = stmt.executeQuery(
                    "SELECT operatorId, fullName, availabilityStatus, hourlyInterventionCount "
                            + "FROM AuthorizedOperator WHERE operatorId = 'OP-101'")) {
                if (rs.next()) {
                    System.out.printf("AuthorizedOperator: id=%s name=%s avail=%s hourlyCount=%d%n",
                            rs.getString("operatorId"), rs.getString("fullName"),
                            rs.getString("availabilityStatus"), rs.getInt("hourlyInterventionCount"));
                }
            }
        }
    }
}
