package ras.domain;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class Trip {

    /**
     * Default constructor
     */
    public Trip() {
    }

    /**
     * 
     */
    private String tripId;

    /**
     * 
     */
    private String pickupLocation;

    /**
     * 
     */
    private String dropoffLocation;

    /**
     * 
     */
    private java.time.LocalDateTime startTime;

    /**
     * 
     */
    private java.time.LocalDateTime endTime;

    /**
     * 
     */
    private Double distanceKm = 0.0;

    /**
     * 
     */
    private Double fareAmount;

    /**
     * 
     */
    private TripStatus status = TripStatus.Requested;

    /**
     * 
     */
    private Boolean accessibleDropoffConfirmed = false;

    /**
     * 
     */
    private Boolean audioRecordingConsent = false;

    /**
     * 
     */
    private String interruptionReason;

    /**
     * 
     */
    private String earlyDropoffLocation;

    /**
     * 
     */
    private Integer replacementEtaMinutes;

    /**
     * 
     */
    private String cxEscalationId;

    /**
     * 
     */
    private Passenger passenger;

    /**
     * 
     */
    private Vehicle vehicle;

    /**
     * 
     */
    private Refund refund;

    /**
     * 
     */
    private Trip replacementTrip;

    /**
     * 
     */
    private List<SafeStop> safeStops;

    /**
     * 
     */
    private List<String> rejectedStops;

    /**
     * 
     */
    private SafeStop chosenStop;

    /**
     * 
     */
    private Boolean dropOffConfirmed = false;










    /**
     * @param pickupLocation 
     * @param dropoffLocation 
     * @param passenger 
     * @param vehicle
     */
    public Trip(String pickupLocation, String dropoffLocation, Passenger passenger, Vehicle vehicle) {
        // TODO implement here
    }

    /**
     * @return
     */
    public Boolean isInProgress() {
        // TODO implement here
        return null;
    }

    /**
     * @return
     */
    public Double getDistanceKm() {
        // TODO implement here
        return null;
    }

    /**
     * @return
     */
    public String getPassengerLanguage() {
        // TODO implement here
        return "";
    }

    /**
     * @return
     */
    public Boolean hasAudioConsent() {
        // TODO implement here
        return null;
    }

    /**
     * @return
     */
    public Boolean hasAccessibilityNeed() {
        // TODO implement here
        return null;
    }

    /**
     * @return
     */
    public String getPassengerNeeds() {
        // TODO implement here
        return "";
    }

    /**
     * @param dropoffLocation
     */
    public void markInterrupted(String dropoffLocation) {
        // TODO implement here
    }

    /**
     * @param reason 
     * @param safeStops 
     * @param dangerousStop 
     * @return
     */
    public TripContext beginInterruption(String reason, List<SafeStop> safeStops, Boolean dangerousStop) {
        // TODO implement here
        return null;
    }

    /**
     * @param locationCoords 
     * @return
     */
    public Boolean selectDropOff(String locationCoords) {
        // TODO implement here
        return null;
    }

    /**
     * @param locationCoords 
     * @return
     */
    public Boolean confirmAccessibleDropOff(String locationCoords) {
        // TODO implement here
        return null;
    }

    /**
     * @return
     */
    public Boolean isAccessibleDropoffConfirmed() {
        // TODO implement here
        return null;
    }

    /**
     * @param locationCoords 
     * @return
     */
    public Boolean confirmSafeDropOff(String locationCoords) {
        // TODO implement here
        return null;
    }

    /**
     * @param locationCoords 
     * @return
     */
    public Boolean rejectDropOff(String locationCoords) {
        // TODO implement here
        return null;
    }

    /**
     * 
     */
    public void keepActive() {
        // TODO implement here
    }

    /**
     * @return
     */
    public Boolean isReadyToEnd() {
        // TODO implement here
        return null;
    }

    /**
     * @return
     */
    public Refund interruptTrip() {
        // TODO implement here
        return null;
    }

    /**
     * @param vehicles 
     * @return
     */
    public Vehicle chooseReplacementVehicle(List<Vehicle> vehicles) {
        // TODO implement here
        return null;
    }

    /**
     * @param aVeh 
     * @return
     */
    public Trip createReplacementTrip(Vehicle aVeh) {
        // TODO implement here
        return null;
    }

    /**
     * @return
     */
    public String escalateToCustomerExperience() {
        // TODO implement here
        return "";
    }

    /**
     * @return
     */
    public InterruptionResult getInterruptionResult() {
        // TODO implement here
        return null;
    }

}