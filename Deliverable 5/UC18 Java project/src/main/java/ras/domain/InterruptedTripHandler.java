package ras.domain;

import java.util.List;
import ras.dataaccess.AssistanceRequestDA;
import ras.dataaccess.DatabaseConnection;
import ras.dataaccess.MapLocationDA;
import ras.dataaccess.RecordingDA;
import ras.dataaccess.RefundDA;
import ras.dataaccess.SafetyIncidentDA;
import ras.dataaccess.TripDA;
import ras.dataaccess.VehicleDA;
import ras.view.InCarDisplayWindow;

/** Use case controller of UC18 Handle Interrupted Trip. It coordinates the objects and holds no business rules. */
public class InterruptedTripHandler {

    private AssistanceRequest currentRequest;
    private Trip currentTrip;

    private final DatabaseConnection database;
    private final InCarDisplayWindow inCarDisplay;
    private final AssistanceRequestDA requestDA;
    private final MapLocationDA locationDA;
    private final TripDA tripDA;
    private final RefundDA refundDA;
    private final VehicleDA vehicleDA;
    private final SafetyIncidentDA incidentDA;
    private final RecordingDA recordingDA;

    public InterruptedTripHandler(DatabaseConnection database, InCarDisplayWindow inCarDisplay) {
        this.database = database;
        this.inCarDisplay = inCarDisplay;
        this.requestDA = new AssistanceRequestDA(database);
        this.locationDA = new MapLocationDA(database);
        this.tripDA = new TripDA(database);
        this.refundDA = new RefundDA(database);
        this.vehicleDA = new VehicleDA(database);
        this.incidentDA = new SafetyIncidentDA(database);
        this.recordingDA = new RecordingDA(database);
    }

    public TripContext initiateTripInterruption(String tripId, String requestId, String reason) {
        AssistanceRequest aReq = requestDA.findRequest(requestId);
        if (aReq == null) throw new IllegalArgumentException("Request " + requestId + " was not found.");
        List<MapLocation> points = locationDA.findSafePoints();
        TripContext context = aReq.openInterruption(tripId, reason, points);
        currentRequest = aReq;
        currentTrip = aReq.getTrip();
        return context;
    }

    /** True when the passenger has an accessibility need, so the window must show the accessibility checks. */
    public Boolean selectDropOffLocation(String tripId, String locationCoords) {
        Boolean need = trip(tripId).selectDropOff(locationCoords);
        tellPassenger(TripUpdate.STOP_SELECTED, currentTrip.getEarlyDropoffLocation());
        return need;
    }

    public Boolean confirmAccessibleDropOff(String tripId, String locationCoords) {
        return trip(tripId).confirmAccessibleDropOff(locationCoords);
    }

    public Boolean confirmSafeDropOff(String tripId, String locationCoords) {
        return trip(tripId).confirmSafeDropOff(locationCoords);
    }

    /** False when every offered stop is rejected. */
    public Boolean rejectDropOffLocation(String tripId, String locationCoords) {
        return trip(tripId).rejectDropOff(locationCoords);
    }

    public void keepTripActive(String tripId) {
        trip(tripId).keepActive();
        tellPassenger(TripUpdate.TRIP_KEPT_ACTIVE);
    }

    public InterruptionResult finalizeInterruptedTrip(String tripId) {
        Trip aTrip = trip(tripId);
        if (!aTrip.isReadyToEnd()) throw new IllegalStateException("Confirm a drop-off point before ending the trip.");

        // The refund and the ended trip are saved together or not at all.
        database.inTransaction(() -> {
            Refund aRef = aTrip.interruptTrip();
            aRef.setRefundId(refundDA.saveRefund(aRef, tripId));
            tripDA.updateTrip(aTrip);
        });
        tellPassenger(TripUpdate.TRIP_ENDED);

        database.inTransaction(() -> {
            Vehicle aVeh = aTrip.chooseReplacementVehicle(vehicleDA.findAvailableVehicles());
            if (aVeh != null) {
                Trip aNew = aTrip.createReplacementTrip(aVeh);
                aNew.setTripId(tripDA.saveTrip(aNew));
                vehicleDA.updateVehicle(aVeh);
            } else {
                aTrip.escalateToCustomerExperience();
            }
            tripDA.updateTrip(aTrip);
        });

        InterruptionResult result = aTrip.getInterruptionResult();
        if (result.hasReplacement()) {
            tellPassenger(TripUpdate.REPLACEMENT_SENT, result.replacementVehicleId(), result.dropOffLocation(), result.etaMinutes().toString());
        } else {
            tellPassenger(TripUpdate.NO_REPLACEMENT);
        }
        return result;
    }

    /** Returns null when the request has no incident or no recording. */
    public LegalHoldConfirmation linkEvidenceToIncident(String tripId, String requestId) {
        trip(tripId);
        SafetyIncident aInc = incidentDA.findIncident(requestId);
        Recording aRec = recordingDA.findRecording(requestId);
        Boolean ok = currentRequest.linkEvidence(aInc, aRec);
        if (!ok) return null;
        recordingDA.updateRecording(aRec);
        return new LegalHoldConfirmation(aInc.getIncidentId(), aRec.getRecordingId(), aRec.isLegalHold());
    }

    private Trip trip(String tripId) {
        if (currentTrip == null || !currentTrip.getTripId().equals(tripId)) {
            throw new IllegalStateException("Open the interruption of trip " + tripId + " first.");
        }
        return currentTrip;
    }

    private void tellPassenger(TripUpdate update, String... details) {
        inCarDisplay.showTripUpdate(currentTrip.getPassengerLanguage(), update, details);
    }
}
