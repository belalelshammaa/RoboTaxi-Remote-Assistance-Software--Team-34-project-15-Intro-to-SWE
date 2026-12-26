package ras;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ras.dataaccess.DataAccessException;
import ras.dataaccess.DatabaseConnection;
import ras.domain.InterruptedTripHandler;
import ras.domain.InterruptionResult;
import ras.domain.LegalHoldConfirmation;
import ras.domain.TripContext;
import ras.domain.TripUpdate;
import ras.view.InCarDisplayWindow;

/** Runs UC18 through the handler on a real SQLite file and reads the rows back with separate SQL. */
class HandleInterruptedTripTest {

    /** Keeps the updates instead of drawing them. */
    static class FakeDisplay extends InCarDisplayWindow {
        final List<String> updates = new ArrayList<>();

        @Override
        public void showTripUpdate(String language, TripUpdate update, String... details) {
            updates.add(language + " " + update + (details.length == 0 ? "" : " " + String.join("|", details)));
        }
    }

    @TempDir Path folder;
    private Path file;
    private DatabaseConnection database;
    private FakeDisplay display;
    private InterruptedTripHandler handler;

    @BeforeEach
    void open() {
        file = folder.resolve("test.db");
        database = new DatabaseConnection(file);
        display = new FakeDisplay();
        handler = new InterruptedTripHandler(database, display);
    }

    @AfterEach
    void close() { database.close(); }

    private String sql(String query) {
        try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + file); Statement s = c.createStatement(); ResultSet rs = s.executeQuery(query)) {
            if (!rs.next()) return null;
            List<String> values = new ArrayList<>();
            for (int i = 1; i <= rs.getMetaData().getColumnCount(); i++) values.add(rs.getString(i));
            return String.join("|", values.stream().map(String::valueOf).toList());
        } catch (SQLException e) {
            throw new AssertionError(e);
        }
    }

    private void run(String statement) {
        try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + file); Statement s = c.createStatement()) {
            s.execute(statement);
        } catch (SQLException e) {
            throw new AssertionError(e);
        }
    }

    private TripContext openSalma() { return handler.initiateTripInterruption("TRP-88210", "REQ-24117", "Road closure"); }

    private TripContext openOmar() { return handler.initiateTripInterruption("TRP-88236", "REQ-24121", "Mechanical fault"); }

    @Test
    void openingShowsTheTripAndTheNearestSafeStopsFirst() {
        TripContext context = openSalma();
        assertEquals("RT-017", context.vehicleId());
        assertEquals("Salma H.", context.passengerName());
        assertEquals(145.0, context.fareAmount());
        assertTrue(context.dangerousStop());
        assertEquals(List.of("Gate 3, South 90th St", "East entrance, main entrance"), context.safeStops().stream().map(s -> s.name()).toList());
        assertEquals(List.of(120, 210), context.safeStops().stream().map(s -> s.distanceMetres()).toList());
    }

    @Test
    void accessibleTripEndsWithRefundAndAccessibleReplacement() {
        String stop = openSalma().safeStops().get(0).coordinates();
        assertTrue(handler.selectDropOffLocation("TRP-88210", stop));
        assertTrue(handler.confirmAccessibleDropOff("TRP-88210", stop));
        InterruptionResult result = handler.finalizeInterruptedTrip("TRP-88210");

        assertEquals("REF-9042", result.refundId());
        assertEquals(145.0, result.cancelledFare());
        assertEquals(0.0, result.newFare());
        // RT-022 is closer but has no wheelchair access.
        assertEquals("RT-034", result.replacementVehicleId());
        assertEquals(4, result.etaMinutes());
        assertNull(result.cxEscalationId());

        assertEquals("INTERRUPTED|0.0|1|Road closure|Gate 3, South 90th St|4|TRP-88237",
                sql("SELECT status, fareAmount, accessibleDropoffConfirmed, interruptionReason, earlyDropoffLocation, replacementEtaMinutes, replacementTripId FROM Trip WHERE tripId = 'TRP-88210'"));
        assertEquals("TRP-88210|145.0|Road closure|ISSUED", sql("SELECT tripId, amount, reason, status FROM Refund WHERE refundId = 'REF-9042'"));
        assertEquals("PAS-301|RT-034|Gate 3, South 90th St|New Cairo Hospital|REQUESTED",
                sql("SELECT passengerId, vehicleId, pickupLocation, dropoffLocation, status FROM Trip WHERE tripId = 'TRP-88237'"));
        assertEquals("DISPATCHED", sql("SELECT status FROM Vehicle WHERE vehicleId = 'RT-034'"));
        assertEquals("AVAILABLE", sql("SELECT status FROM Vehicle WHERE vehicleId = 'RT-022'"));
        assertEquals(List.of("English STOP_SELECTED Gate 3, South 90th St", "English TRIP_ENDED", "English REPLACEMENT_SENT RT-034|Gate 3, South 90th St|4"), display.updates);
    }

    @Test
    void theShortConfirmationIsRefusedForAPassengerWithAnAccessibilityNeed() {
        String stop = openSalma().safeStops().get(0).coordinates();
        handler.selectDropOffLocation("TRP-88210", stop);
        assertFalse(handler.confirmSafeDropOff("TRP-88210", stop));
        assertThrows(IllegalStateException.class, () -> handler.finalizeInterruptedTrip("TRP-88210"));
        assertEquals("IN_PROGRESS|145.0", sql("SELECT status, fareAmount FROM Trip WHERE tripId = 'TRP-88210'"));
    }

    @Test
    void selectingAnotherStopClearsTheConfirmation() {
        TripContext context = openSalma();
        String first = context.safeStops().get(0).coordinates(), second = context.safeStops().get(1).coordinates();
        handler.selectDropOffLocation("TRP-88210", first);
        handler.confirmAccessibleDropOff("TRP-88210", first);
        handler.selectDropOffLocation("TRP-88210", second);
        assertFalse(handler.confirmAccessibleDropOff("TRP-88210", first));
        assertThrows(IllegalStateException.class, () -> handler.finalizeInterruptedTrip("TRP-88210"));
    }

    @Test
    void rejectingEveryStopKeepsTheTripAndFare() {
        TripContext context = openSalma();
        String before = sql("SELECT * FROM Trip WHERE tripId = 'TRP-88210'");
        String first = context.safeStops().get(0).coordinates(), second = context.safeStops().get(1).coordinates();
        handler.selectDropOffLocation("TRP-88210", first);
        assertTrue(handler.rejectDropOffLocation("TRP-88210", first));
        handler.selectDropOffLocation("TRP-88210", second);
        assertFalse(handler.rejectDropOffLocation("TRP-88210", second));
        handler.keepTripActive("TRP-88210");
        assertEquals(before, sql("SELECT * FROM Trip WHERE tripId = 'TRP-88210'"));
        assertEquals("1", sql("SELECT COUNT(*) FROM Refund"));
        assertEquals("English TRIP_KEPT_ACTIVE", display.updates.get(display.updates.size() - 1));
    }

    @Test
    void withoutACarInTimeTheCaseGoesToCustomerExperience() {
        String stop = openOmar().safeStops().get(0).coordinates();
        assertFalse(handler.selectDropOffLocation("TRP-88236", stop));
        assertTrue(handler.confirmSafeDropOff("TRP-88236", stop));
        InterruptionResult result = handler.finalizeInterruptedTrip("TRP-88236");
        assertFalse(result.hasReplacement());
        assertEquals("CX-88236", result.cxEscalationId());
        assertEquals("INTERRUPTED|0.0|CX-88236|null|null", sql("SELECT status, fareAmount, cxEscalationId, replacementTripId, replacementEtaMinutes FROM Trip WHERE tripId = 'TRP-88236'"));
        assertEquals("96.0", sql("SELECT amount FROM Refund WHERE tripId = 'TRP-88236'"));
        assertEquals("Arabic NO_REPLACEMENT", display.updates.get(display.updates.size() - 1));
    }

    @Test
    void linkingEvidencePutsTheRecordingOnHold() {
        openSalma();
        LegalHoldConfirmation held = handler.linkEvidenceToIncident("TRP-88210", "REQ-24117");
        assertEquals("INC-073", held.incidentId());
        assertEquals("REC-5120", held.recordingId());
        assertTrue(held.retentionOverride());
        assertEquals("1|Evidence for incident INC-073", sql("SELECT legalHold, legalHoldReason FROM Recording WHERE recordingId = 'REC-5120'"));
    }

    @Test
    void evidenceIsNotLinkedWhenThereIsNoIncident() {
        openOmar();
        assertNull(handler.linkEvidenceToIncident("TRP-88236", "REQ-24121"));
        assertEquals("0", sql("SELECT legalHold FROM Recording WHERE recordingId = 'REC-5124'"));
    }

    @Test
    void wrongInputIsRefusedWithAReason() {
        assertEquals("Request REQ-1 was not found.",
                assertThrows(IllegalArgumentException.class, () -> handler.initiateTripInterruption("TRP-88210", "REQ-1", "Road closure")).getMessage());
        assertEquals("Request REQ-24121 was not raised on trip TRP-88210.",
                assertThrows(IllegalArgumentException.class, () -> handler.initiateTripInterruption("TRP-88210", "REQ-24121", "Road closure")).getMessage());
        assertThrows(IllegalArgumentException.class, () -> handler.initiateTripInterruption("TRP-88210", "REQ-24117", " "));
        assertThrows(IllegalStateException.class, () -> handler.finalizeInterruptedTrip("TRP-88210"));
    }

    @Test
    void anEndedTripCannotBeInterruptedAgain() {
        String stop = openOmar().safeStops().get(0).coordinates();
        handler.selectDropOffLocation("TRP-88236", stop);
        handler.confirmSafeDropOff("TRP-88236", stop);
        handler.finalizeInterruptedTrip("TRP-88236");
        assertThrows(IllegalStateException.class, this::openOmar);
        assertThrows(IllegalStateException.class, () -> handler.finalizeInterruptedTrip("TRP-88236"));
        assertEquals("1", sql("SELECT COUNT(*) FROM Refund WHERE tripId = 'TRP-88236'"));
    }

    @Test
    void theRefundIsRolledBackWhenTheTripCannotBeSaved() {
        run("CREATE TRIGGER stop_update BEFORE UPDATE ON Trip BEGIN SELECT RAISE(ABORT, 'disk error'); END");
        String stop = openOmar().safeStops().get(0).coordinates();
        handler.selectDropOffLocation("TRP-88236", stop);
        handler.confirmSafeDropOff("TRP-88236", stop);
        assertThrows(DataAccessException.class, () -> handler.finalizeInterruptedTrip("TRP-88236"));
        assertNull(sql("SELECT refundId FROM Refund WHERE tripId = 'TRP-88236'"));
        assertEquals("IN_PROGRESS|96.0", sql("SELECT status, fareAmount FROM Trip WHERE tripId = 'TRP-88236'"));
    }
}
