package ras.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class AssistanceRequest {

    /** Safe stops further away than this are not offered to the passenger. */
    private static final int MAX_WALK_METRES = 500;

    private final String requestId;
    private final ProblemType problemType;
    private final PriorityLevel priorityLevel;
    private final Double confidenceScore;
    private final LocalDateTime raisedAt;
    private final LocalDateTime assignedAt;
    private final LocalDateTime resolvedAt;
    private final RequestStatus status;
    private final Boolean isDangerousStop;
    private final Integer videoDelayMs;
    private final Boolean pathDrawingBlocked;
    private final Trip trip;
    private final MapLocation location;

    public AssistanceRequest(String requestId, ProblemType problemType, PriorityLevel priorityLevel, Double confidenceScore,
                             LocalDateTime raisedAt, LocalDateTime assignedAt, LocalDateTime resolvedAt, RequestStatus status,
                             Boolean isDangerousStop, Integer videoDelayMs, Boolean pathDrawingBlocked, Trip trip, MapLocation location) {
        this.requestId = requestId;
        this.problemType = problemType;
        this.priorityLevel = priorityLevel;
        this.confidenceScore = confidenceScore;
        this.raisedAt = raisedAt;
        this.assignedAt = assignedAt;
        this.resolvedAt = resolvedAt;
        this.status = status;
        this.isDangerousStop = isDangerousStop;
        this.videoDelayMs = videoDelayMs;
        this.pathDrawingBlocked = pathDrawingBlocked;
        this.trip = trip;
        this.location = location;
    }

    /**
     * Checks that the request belongs to the trip, keeps the safe points that are close enough,
     * nearest first, and passes the interruption to the trip.
     */
    public TripContext openInterruption(String tripId, String reason, List<MapLocation> points) {
        if (trip == null || !trip.getTripId().equals(tripId)) {
            throw new IllegalArgumentException("Request " + requestId + " was not raised on trip " + tripId + ".");
        }
        List<SafeStop> safeStops = new ArrayList<>();
        for (MapLocation point : points) {
            Integer metres = location.distanceTo(point);
            if (metres <= MAX_WALK_METRES) safeStops.add(new SafeStop(point.getLocationName(), point.getCoordinates(), metres));
        }
        safeStops.sort(Comparator.comparing(SafeStop::distanceMetres));
        return trip.beginInterruption(reason, safeStops, isDangerousStop);
    }

    public Trip getTrip() { return trip; }

    /** Places the recording of this request on hold for the incident. False when one of the two is missing. */
    public Boolean linkEvidence(SafetyIncident aInc, Recording aRec) {
        if (aInc == null || aRec == null) return false;
        aRec.placeLegalHold(aInc.getIncidentId());
        return true;
    }

    public String getRequestId() { return requestId; }
    public ProblemType getProblemType() { return problemType; }
    public PriorityLevel getPriorityLevel() { return priorityLevel; }
    public Double getConfidenceScore() { return confidenceScore; }
    public LocalDateTime getRaisedAt() { return raisedAt; }
    public LocalDateTime getAssignedAt() { return assignedAt; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public RequestStatus getStatus() { return status; }
    public Boolean isDangerousStop() { return isDangerousStop; }
    public Integer getVideoDelayMs() { return videoDelayMs; }
    public Boolean isPathDrawingBlocked() { return pathDrawingBlocked; }
    public MapLocation getMapLocation() { return location; }
}
