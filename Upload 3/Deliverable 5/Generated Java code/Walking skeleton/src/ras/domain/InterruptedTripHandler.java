package ras.domain;

import ras.view.InCarDisplayWindow;
import ras.dataaccess.TripDA;
import ras.dataaccess.MapLocationDA;
import ras.dataaccess.VehicleDA;
import ras.dataaccess.AssistanceRequestDA;
import ras.dataaccess.RefundDA;
import ras.dataaccess.SafetyIncidentDA;
import ras.dataaccess.RecordingDA;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class InterruptedTripHandler {

    /**
     * Default constructor
     */
    public InterruptedTripHandler() {
    }

    /**
     * 
     */
    private AssistanceRequest currentRequest;

    /**
     * 
     */
    private Trip currentTrip;




    /**
     * 
     */
    private InCarDisplayWindow inCarDisplayWindow;

    /**
     * 
     */
    private TripDA tripDA;

    /**
     * 
     */
    private MapLocationDA mapLocationDA;

    /**
     * 
     */
    private VehicleDA vehicleDA;

    /**
     * 
     */
    private AssistanceRequestDA assistanceRequestDA;

    /**
     * 
     */
    private RefundDA refundDA;

    /**
     * 
     */
    private SafetyIncidentDA safetyIncidentDA;

    /**
     * 
     */
    private RecordingDA recordingDA;

    /**
     * @param tripId 
     * @param requestId 
     * @param reason 
     * @return
     */
    public TripContext initiateTripInterruption(String tripId, String requestId, String reason) {
        // TODO implement here
        return null;
    }

    /**
     * @param tripId 
     * @param locationCoords 
     * @return
     */
    public Boolean selectDropOffLocation(String tripId, String locationCoords) {
        // TODO implement here
        return null;
    }

    /**
     * @param tripId 
     * @param locationCoords 
     * @return
     */
    public Boolean confirmAccessibleDropOff(String tripId, String locationCoords) {
        // TODO implement here
        return null;
    }

    /**
     * @param tripId 
     * @param locationCoords 
     * @return
     */
    public Boolean confirmSafeDropOff(String tripId, String locationCoords) {
        // TODO implement here
        return null;
    }

    /**
     * @param tripId 
     * @param locationCoords 
     * @return
     */
    public Boolean rejectDropOffLocation(String tripId, String locationCoords) {
        // TODO implement here
        return null;
    }

    /**
     * @param tripId
     */
    public void keepTripActive(String tripId) {
        // TODO implement here
    }

    /**
     * @param tripId 
     * @return
     */
    public InterruptionResult finalizeInterruptedTrip(String tripId) {
        // TODO implement here
        return null;
    }

    /**
     * @param tripId 
     * @param requestId 
     * @return
     */
    public LegalHoldConfirmation linkEvidenceToIncident(String tripId, String requestId) {
        // TODO implement here
        return null;
    }

}