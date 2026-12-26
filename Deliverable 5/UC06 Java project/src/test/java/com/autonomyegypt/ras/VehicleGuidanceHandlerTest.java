package com.autonomyegypt.ras;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.autonomyegypt.ras.controller.VehicleGuidanceHandler;
import com.autonomyegypt.ras.dataaccess.DatabaseConnection;
import com.autonomyegypt.ras.domain.AssistanceRequest;
import com.autonomyegypt.ras.domain.InstructionResult;
import com.autonomyegypt.ras.domain.InstructionType;
import com.autonomyegypt.ras.domain.RequestStatus;
import com.autonomyegypt.ras.domain.ResolutionResult;
import com.autonomyegypt.ras.domain.WorkspaceData;
import com.autonomyegypt.ras.view.VehicleInterface;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class VehicleGuidanceHandlerTest {
    @TempDir
    Path tempDir;

    private DatabaseConnection db;
    private VehicleGuidanceHandler handler;

    @BeforeEach
    void setUp() {
        Path dbFile = tempDir.resolve("test_ras_uc06.db");
        db = new DatabaseConnection(dbFile.toString());
        db.seedDemoData();
        handler = new VehicleGuidanceHandler(db, new VehicleInterface());
    }

    @AfterEach
    void tearDown() {
        if (db != null) {
            db.close();
        }
    }

    @Test
    void test01_queueReturnsStrictPriorityOrder() {
        List<AssistanceRequest> queue = handler.getPriorityQueue();
        assertEquals(4, queue.size());
        assertEquals("REQ-24115", queue.get(0).getRequestId());
        assertEquals("REQ-24116", queue.get(1).getRequestId());
        assertEquals("REQ-24117", queue.get(2).getRequestId());
        assertEquals("REQ-24118", queue.get(3).getRequestId());
    }

    @Test
    void test02_remoteAssistantOpensAssignedWithAudioConsentAndNotice() throws Exception {
        WorkspaceData data = handler.openAssistanceRequest("REQ-24117", "OP-101");
        assertTrue(data.isAudioRecordingActive());
        assertNotNull(data.getRecording());
        assertTrue(data.getRecording().isVisibleNoticeDisplayed());
        assertEquals("English", data.getPassengerLanguage());

        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT hasCabinAudio, visibleNoticeDisplayed FROM Recording WHERE requestId = ?")) {
            ps.setString(1, "REQ-24117");
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                assertEquals(1, rs.getInt("hasCabinAudio"));
                assertEquals(1, rs.getInt("visibleNoticeDisplayed"));
            }
        }
    }

    @Test
    void test03_requestWithoutAudioConsentStartsVideoOnlyRecording() throws Exception {
        WorkspaceData data = handler.openAssistanceRequest("REQ-24116", "OP-102");
        assertFalse(data.isAudioRecordingActive());
        assertNotNull(data.getRecording());
        assertTrue(data.getRecording().isVisibleNoticeDisplayed());
        assertEquals("Arabic", data.getPassengerLanguage());

        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT hasCabinAudio, visibleNoticeDisplayed FROM Recording WHERE requestId = ?")) {
            ps.setString(1, "REQ-24116");
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                assertEquals(0, rs.getInt("hasCabinAudio"));
                assertEquals(1, rs.getInt("visibleNoticeDisplayed"));
            }
        }
    }

    @Test
    void test04_shiftSupervisorAllowedOnUnassignedDangerousStop() {
        WorkspaceData data = handler.openAssistanceRequest("REQ-24115", "OP-201");
        assertEquals("REQ-24115", data.getRequest().getRequestId());
        assertEquals("OP-201", data.getOperator().getOperatorId());
        assertNull(data.getRequest().getAssignedOperator());
    }

    @Test
    void test05_shiftSupervisorDeniedOnAlreadyClaimedRequest() {
        SecurityException ex = assertThrows(SecurityException.class,
                () -> handler.openAssistanceRequest("REQ-24117", "OP-201"));
        assertTrue(ex.getMessage().contains("Temporary authority revoked"));
    }

    @Test
    void test06_latencyWithinLimitKeepsPathDrawingEnabled() {
        boolean blocked = handler.checkVideoDelay("REQ-24117", 180);
        assertFalse(blocked);
        AssistanceRequest reloaded = handler.findRequest("REQ-24117");
        assertTrue(reloaded.canDrawPath());
    }

    @Test
    void test07_latencyAbove500BlocksDrawShortPath() throws Exception {
        boolean blocked = handler.checkVideoDelay("REQ-24117", 742);
        assertTrue(blocked);

        InstructionResult res = handler.submitInstruction(
                "REQ-24117", "OP-101", InstructionType.DRAW_SHORT_PATH, "bypass:14m");
        assertFalse(res.isSuccess());
        assertTrue(res.isBlockedByLatency());

        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT COUNT(*) AS cnt FROM Instruction WHERE requestId = 'REQ-24117'")) {
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                assertEquals(0, rs.getInt("cnt"));
            }
        }
    }

    @Test
    void test08_latencyAbove500StillAllowsConfirmPathAndWait() {
        handler.checkVideoDelay("REQ-24117", 742);

        InstructionResult confirm = handler.submitInstruction(
                "REQ-24117", "OP-101", InstructionType.CONFIRM_PATH, "lane:center-clear");
        InstructionResult hold = handler.submitInstruction(
                "REQ-24117", "OP-101", InstructionType.WAIT, "hold:current-lane");

        assertTrue(confirm.isSuccess());
        assertTrue(hold.isSuccess());
        assertTrue(confirm.isVehicleAcknowledged());
        assertTrue(hold.isVehicleAcknowledged());
    }

    @Test
    void test09_validConfirmPathPersistsInstructionRow() throws Exception {
        InstructionResult res = handler.submitInstruction(
                "REQ-24117", "OP-101", InstructionType.CONFIRM_PATH, "lane:left-bypass");
        assertTrue(res.isSuccess());
        assertNotNull(res.getInstruction().getInstructionId());

        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT operatorId, instructionType, videoDelayMs, issuedAt FROM Instruction WHERE instructionId = ?")) {
            ps.setString(1, res.getInstruction().getInstructionId());
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                assertEquals("OP-101", rs.getString("operatorId"));
                assertEquals("CONFIRM_PATH", rs.getString("instructionType"));
                assertEquals(180, rs.getInt("videoDelayMs"));
                assertNotNull(rs.getString("issuedAt"));
            }
        }
    }

    @Test
    void test10_endTripBlockedWhenWheelchairChecksIncomplete() {
        boolean confirmed = handler.confirmDropoffSuitability(
                "REQ-24117", "Gate 3", true, true, false);
        assertFalse(confirmed);

        InstructionResult res = handler.submitInstruction(
                "REQ-24117", "OP-101", InstructionType.END_TRIP, "dropoff:Gate 3");
        assertFalse(res.isSuccess());
        assertTrue(res.isBlockedByAccessibility());
    }

    @Test
    void test11_endTripAllowedAfterAllThreeAccessibilityChecks() throws Exception {
        boolean confirmed = handler.confirmDropoffSuitability(
                "REQ-24117", "Gate 3, South 90th St", true, true, true);
        assertTrue(confirmed);

        InstructionResult res = handler.submitInstruction(
                "REQ-24117", "OP-101", InstructionType.END_TRIP, "dropoff:Gate 3, South 90th St");
        assertTrue(res.isSuccess());
        assertEquals(RequestStatus.SAFE_STOP, res.getUpdatedStatus());

        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT accessibleDropoffConfirmed, dropoffLocation, status, endTime FROM Trip WHERE tripId = 'TRP-88210'")) {
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                assertEquals(1, rs.getInt("accessibleDropoffConfirmed"));
                assertEquals("Gate 3, South 90th St", rs.getString("dropoffLocation"));
                assertEquals("INTERRUPTED", rs.getString("status"));
                assertNotNull(rs.getString("endTime"));
            }
        }
    }

    @Test
    void test12_resolveRequestAtomicallyUpdatesRequestRecordingAndAssistant() throws Exception {
        ResolutionResult res = handler.resolveRequest(
                "REQ-24117", "OP-101", "Obstacle cleared safely.");
        assertTrue(res.isSuccess());
        assertEquals(RequestStatus.RESOLVED, res.getFinalStatus());
        assertTrue(res.isRecordingStopped());
        assertEquals(4, res.getUpdatedHourlyInterventionCount());

        try (Statement stmt = db.getConnection().createStatement()) {
            try (ResultSet rs = stmt.executeQuery(
                    "SELECT status, resolvedAt FROM AssistanceRequest WHERE requestId = 'REQ-24117'")) {
                assertTrue(rs.next());
                assertEquals("RESOLVED", rs.getString("status"));
                assertNotNull(rs.getString("resolvedAt"));
            }
            try (ResultSet rs = stmt.executeQuery(
                    "SELECT stoppedAt FROM Recording WHERE recordingId = 'REC-5120'")) {
                assertTrue(rs.next());
                assertNotNull(rs.getString("stoppedAt"));
            }
            try (ResultSet rs = stmt.executeQuery(
                    "SELECT hourlyInterventionCount, availabilityStatus FROM AuthorizedOperator WHERE operatorId = 'OP-101'")) {
                assertTrue(rs.next());
                assertEquals(4, rs.getInt("hourlyInterventionCount"));
                assertEquals("AVAILABLE", rs.getString("availabilityStatus"));
            }
        }
    }

    @Test
    void test13_transactionRollbackLeavesRecordingAndAssistantUnchanged() throws Exception {
        try (Statement stmt = db.getConnection().createStatement()) {
            stmt.execute("CREATE TRIGGER fail_operator_update BEFORE UPDATE ON AuthorizedOperator "
                    + "BEGIN SELECT RAISE(ABORT, 'Simulated DB failure'); END;");
        }

        assertThrows(RuntimeException.class,
                () -> handler.resolveRequest("REQ-24117", "OP-101", "Should rollback"));

        try (Statement stmt = db.getConnection().createStatement()) {
            try (ResultSet rs = stmt.executeQuery(
                    "SELECT status, resolvedAt FROM AssistanceRequest WHERE requestId = 'REQ-24117'")) {
                assertTrue(rs.next());
                assertEquals("ASSIGNED", rs.getString("status"));
                assertNull(rs.getString("resolvedAt"));
            }
            try (ResultSet rs = stmt.executeQuery(
                    "SELECT stoppedAt FROM Recording WHERE recordingId = 'REC-5120'")) {
                assertTrue(rs.next());
                assertNull(rs.getString("stoppedAt"));
            }
            try (ResultSet rs = stmt.executeQuery(
                    "SELECT hourlyInterventionCount FROM AuthorizedOperator WHERE operatorId = 'OP-101'")) {
                assertTrue(rs.next());
                assertEquals(3, rs.getInt("hourlyInterventionCount"));
            }
        }
    }

    @Test
    void test14_staticThreeLayerArchitectureImportsCheck() throws IOException {
        Path srcMain = Paths.get("src/main/java/com/autonomyegypt/ras");
        assertTrue(Files.isDirectory(srcMain), "Expected source root: " + srcMain.toAbsolutePath());

        Path domainDir = srcMain.resolve("domain");
        try (Stream<Path> files = Files.walk(domainDir)) {
            for (Path file : files.filter(p -> p.toString().endsWith(".java")).toArray(Path[]::new)) {
                String content = Files.readString(file, StandardCharsets.UTF_8);
                assertFalse(content.contains("import java.sql"), "domain imports java.sql: " + file);
                assertFalse(content.contains("dataaccess"), "domain references dataaccess: " + file);
                assertFalse(content.contains("import javafx"), "domain imports javafx: " + file);
                assertFalse(content.contains("com.autonomyegypt.ras.view"), "domain imports view: " + file);
            }
        }

        Path viewDir = srcMain.resolve("view");
        try (Stream<Path> files = Files.walk(viewDir)) {
            for (Path file : files.filter(p -> p.toString().endsWith(".java")).toArray(Path[]::new)) {
                String content = Files.readString(file, StandardCharsets.UTF_8);
                assertFalse(content.contains("import java.sql"), "view imports java.sql: " + file);
                assertFalse(content.contains("sqlite"), "view references sqlite: " + file);
                assertFalse(content.contains("com.autonomyegypt.ras.dataaccess"), "view imports dataaccess: " + file);
            }
        }
    }
}
