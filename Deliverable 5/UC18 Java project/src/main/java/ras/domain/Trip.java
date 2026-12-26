package ras.domain;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Trip {

    /** A car that needs longer than this is not offered as a replacement. */
    private static final int MAX_ETA_MINUTES = 15;

    private String tripId;
    private final String pickupLocation;
    private final String dropoffLocation;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Double distanceKm = 0.0;
    private Double fareAmount = 0.0;
    private TripStatus status = TripStatus.REQUESTED;
    private Boolean accessibleDropoffConfirmed = false;
    private Boolean audioRecordingConsent = false;
    private String interruptionReason;
    private String earlyDropoffLocation;
    private Integer replacementEtaMinutes;
    private String cxEscalationId;
    private final Passenger passenger;
    private final Vehicle vehicle;
    private Refund refund;
    private Trip replacementTrip;

    // Only used while the interruption is open. They are never saved.
    private List<SafeStop> safeStops = List.of();
    private final Set<String> rejectedStops = new HashSet<>();
    private SafeStop chosenStop;
    private Boolean dropOffConfirmed = false;

    /** Creates a new trip, for example the replacement trip. TripDA.saveTrip() assigns the key. */
    public Trip(String pickupLocation, String dropoffLocation, Passenger passenger, Vehicle vehicle) {
        this.pickupLocation = pickupLocation;
        this.dropoffLocation = dropoffLocation;
        this.passenger = passenger;
        this.vehicle = vehicle;
    }

    /** Used by TripDA to rebuild a trip from its row. */
    public Trip(String tripId, String pickupLocation, String dropoffLocation, LocalDateTime startTime, LocalDateTime endTime,
                Double distanceKm, Double fareAmount, TripStatus status, Boolean accessibleDropoffConfirmed,
                Boolean audioRecordingConsent, String interruptionReason, String earlyDropoffLocation,
                Integer replacementEtaMinutes, String cxEscalationId, Passenger passenger, Vehicle vehicle) {
        this(pickupLocation, dropoffLocation, passenger, vehicle);
        this.tripId = tripId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.distanceKm = distanceKm;
        this.fareAmount = fareAmount;
        this.status = status;
        this.accessibleDropoffConfirmed = accessibleDropoffConfirmed;
        this.audioRecordingConsent = audioRecordingConsent;
        this.interruptionReason = interruptionReason;
        this.earlyDropoffLocation = earlyDropoffLocation;
        this.replacementEtaMinutes = replacementEtaMinutes;
        this.cxEscalationId = cxEscalationId;
    }

    // ---- opening the interruption

    public TripContext beginInterruption(String reason, List<SafeStop> safeStops, Boolean dangerousStop) {
        if (status != TripStatus.IN_PROGRESS) {
            throw new IllegalStateException("Trip " + tripId + " is not in progress, so it cannot be interrupted.");
        }
        if (reason == null || reason.isBlank()) throw new IllegalArgumentException("A reason is required.");
        this.interruptionReason = reason;
        this.safeStops = List.copyOf(safeStops);
        return new TripContext(tripId, vehicle.getVehicleId(), passenger.getFullName(), passenger.getPreferredLanguage(),
                passenger.getAccessibilityNeeds(), fareAmount, reason, this.safeStops, dangerousStop);
    }

    // ---- choosing the stop

    /** Selecting a stop clears the earlier confirmation. Selecting a rejected stop again undoes the rejection. */
    public Boolean selectDropOff(String locationCoords) {
        chosenStop = findStop(locationCoords);
        rejectedStops.remove(locationCoords);
        earlyDropoffLocation = chosenStop.name();
        dropOffConfirmed = false;
        accessibleDropoffConfirmed = false;
        return passenger.hasAccessibilityNeed();
    }

    /** The assistant confirmed that the passenger can use this stop (Assumption 4, FR-23). */
    public Boolean confirmAccessibleDropOff(String locationCoords) {
        if (!isChosen(locationCoords)) return false;
        accessibleDropoffConfirmed = true;
        dropOffConfirmed = true;
        return true;
    }

    /** The short confirmation is refused when the passenger has a recorded accessibility need. */
    public Boolean confirmSafeDropOff(String locationCoords) {
        if (!isChosen(locationCoords) || passenger.hasAccessibilityNeed()) return false;
        dropOffConfirmed = true;
        return true;
    }

    /** Returns false when no other offered stop is left. */
    public Boolean rejectDropOff(String locationCoords) {
        rejectedStops.add(findStop(locationCoords).coordinates());
        if (isChosen(locationCoords)) clearChoice();
        return rejectedStops.size() < safeStops.size();
    }

    /** No stop is suitable: the trip and its fare stay as they were. */
    public void keepActive() {
        clearChoice();
        interruptionReason = null;
    }

    // ---- ending the trip

    public Boolean isReadyToEnd() {
        return status == TripStatus.IN_PROGRESS && dropOffConfirmed
                && (accessibleDropoffConfirmed || !passenger.hasAccessibilityNeed());
    }

    /** Ends the trip, cancels the fare and creates the refund for the same amount (FR-17). */
    public Refund interruptTrip() {
        if (!isReadyToEnd()) throw new IllegalStateException("The drop-off point is not confirmed.");
        refund = new Refund(fareAmount, interruptionReason);
        fareAmount = 0.0;
        endTime = LocalDateTime.now().withNano(0);
        status = TripStatus.INTERRUPTED;
        return refund;
    }

    /** The suitable car that arrives first, or null when none can arrive in time. */
    public Vehicle chooseReplacementVehicle(List<Vehicle> vehicles) {
        Vehicle best = null;
        for (Vehicle candidate : vehicles) {
            if (!candidate.isSuitableFor(accessibleDropoffConfirmed)) continue;
            Integer eta = candidate.calculateEta(chosenStop.coordinates());
            if (eta <= MAX_ETA_MINUTES && (best == null || eta < replacementEtaMinutes)) {
                best = candidate;
                replacementEtaMinutes = eta;
            }
        }
        return best;
    }

    /** The new trip starts at the early drop-off point and keeps the first destination. */
    public Trip createReplacementTrip(Vehicle aVeh) {
        replacementTrip = new Trip(earlyDropoffLocation, dropoffLocation, passenger, aVeh);
        aVeh.dispatch();
        return replacementTrip;
    }

    /** One escalation per trip, so the number of the trip is reused. */
    public String escalateToCustomerExperience() {
        cxEscalationId = "CX-" + tripId.substring(tripId.indexOf('-') + 1);
        return cxEscalationId;
    }

    public InterruptionResult getInterruptionResult() {
        boolean replaced = replacementTrip != null;
        return new InterruptionResult(tripId, refund.getRefundId(), refund.getAmount(), fareAmount, endTime, earlyDropoffLocation,
                replaced ? replacementTrip.tripId : null, replaced ? replacementTrip.vehicle.getVehicleId() : null,
                replacementEtaMinutes, cxEscalationId);
    }

    public String getPassengerLanguage() { return passenger.getPreferredLanguage(); }

    // ---- helpers

    private SafeStop findStop(String locationCoords) {
        return safeStops.stream().filter(s -> s.coordinates().equals(locationCoords)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("This point is not one of the offered safe stops."));
    }

    private boolean isChosen(String locationCoords) {
        return chosenStop != null && chosenStop.coordinates().equals(locationCoords);
    }

    private void clearChoice() {
        chosenStop = null;
        earlyDropoffLocation = null;
        dropOffConfirmed = false;
        accessibleDropoffConfirmed = false;
    }

    public String getTripId() { return tripId; }
    public void setTripId(String tripId) { this.tripId = tripId; }
    public String getPickupLocation() { return pickupLocation; }
    public String getDropoffLocation() { return dropoffLocation; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public Double getDistanceKm() { return distanceKm; }
    public Double getFareAmount() { return fareAmount; }
    public TripStatus getStatus() { return status; }
    public Boolean isAccessibleDropoffConfirmed() { return accessibleDropoffConfirmed; }
    public Boolean hasAudioRecordingConsent() { return audioRecordingConsent; }
    public String getInterruptionReason() { return interruptionReason; }
    public String getEarlyDropoffLocation() { return earlyDropoffLocation; }
    public Integer getReplacementEtaMinutes() { return replacementEtaMinutes; }
    public String getCxEscalationId() { return cxEscalationId; }
    public Passenger getPassenger() { return passenger; }
    public Vehicle getVehicle() { return vehicle; }
    public Refund getRefund() { return refund; }
    public Trip getReplacementTrip() { return replacementTrip; }
}
