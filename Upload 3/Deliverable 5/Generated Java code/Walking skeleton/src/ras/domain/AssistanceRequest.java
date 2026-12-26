package ras.domain;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class AssistanceRequest {

    /**
     * Default constructor
     */
    public AssistanceRequest() {
    }

    /**
     * 
     */
    private String requestId;

    /**
     * 
     */
    private ProblemType problemType;

    /**
     * 
     */
    private PriorityLevel priorityLevel;

    /**
     * 
     */
    private Double confidenceScore;

    /**
     * 
     */
    private java.time.LocalDateTime raisedAt;

    /**
     * 
     */
    private java.time.LocalDateTime assignedAt;

    /**
     * 
     */
    private java.time.LocalDateTime resolvedAt;

    /**
     * 
     */
    private RequestStatus status = RequestStatus.Pending;

    /**
     * 
     */
    private Boolean isDangerousStop = false;

    /**
     * 
     */
    private Integer videoDelayMs = 0;

    /**
     * 
     */
    private Boolean pathDrawingBlocked = false;

    /**
     * 
     */
    private String resolutionNotes;

    /**
     * 
     */
    private Vehicle vehicle;

    /**
     * 
     */
    private MapLocation location;

    /**
     * 
     */
    private Trip trip;

    /**
     * 
     */
    private AuthorizedOperator operator;

    /**
     * 
     */
    private FieldSupportVisit visit;

    /**
     * 
     */
    private Recording recording;

    /**
     * 
     */
    private List<Instruction> instructions;

    /**
     * 
     */
    private SafetyIncident incident;






















    /**
     * @param vehicle 
     * @param location 
     * @param trip 
     * @param problemType 
     * @param confidenceScore
     */
    public AssistanceRequest(Vehicle vehicle, MapLocation location, Trip trip, ProblemType problemType, Double confidenceScore) {
        // TODO implement here
    }

    /**
     * @return
     */
    private PriorityLevel determinePriority() {
        // TODO implement here
        return null;
    }

    /**
     * @param priorityLevel
     */
    public void setPriorityLevel(PriorityLevel priorityLevel) {
        // TODO implement here
    }

    /**
     * @param anOperator
     */
    public void assignOperator(AuthorizedOperator anOperator) {
        // TODO implement here
    }

    /**
     * @return
     */
    public Boolean isUnassigned() {
        return operator == null && assignedAt == null;
    }

    /**
     * @param anOperator 
     * @return
     */
    public Boolean isAuthorized(AuthorizedOperator anOperator) {
        // TODO implement here
        return null;
    }

    /**
     * @param now 
     * @return
     */
    public Integer getWaitingSeconds(java.time.LocalDateTime now) {
        return (int) java.time.Duration.between(raisedAt, now).toSeconds();
    }

    /**
     * @return
     */
    public String getLocation() {
        return location.getCoordinates();
    }

    /**
     * @return
     */
    public RequestStatus getStatus() {
        // TODO implement here
        return null;
    }

    /**
     * @param status
     */
    public void setStatus(RequestStatus status) {
        // TODO implement here
    }

    /**
     * @return
     */
    public Trip getTrip() {
        // TODO implement here
        return null;
    }

    /**
     * @return
     */
    public Boolean hasPassengerOnBoard() {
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
    public Boolean hasAccessibilityNeed() {
        // TODO implement here
        return null;
    }

    /**
     * @param delayMs 
     * @return
     */
    public Boolean updateVideoDelay(Integer delayMs) {
        // TODO implement here
        return null;
    }

    /**
     * @return
     */
    public Boolean isPathDrawingBlocked() {
        // TODO implement here
        return null;
    }

    /**
     * @return
     */
    public Boolean canDrawPath() {
        // TODO implement here
        return null;
    }

    /**
     * @param videoUri 
     * @param audioConsent 
     * @return
     */
    public Recording startRecording(String videoUri, Boolean audioConsent) {
        // TODO implement here
        return null;
    }

    /**
     * @param actor 
     * @param instructionType 
     * @param pathData 
     * @return
     */
    public Instruction recordInstruction(AuthorizedOperator actor, InstructionType instructionType, String pathData) {
        // TODO implement here
        return null;
    }

    /**
     * @param notes
     */
    public void resolve(String notes) {
        // TODO implement here
    }

    /**
     * @return
     */
    public HandoverCaseSummary getHandoverDetails() {
        // TODO implement here
        return null;
    }

    /**
     * @param incomingOp 
     * @return
     */
    public java.time.LocalDateTime transferTo(AuthorizedOperator incomingOp) {
        // TODO implement here
        return null;
    }

    /**
     * @param actionType 
     * @param targetOp 
     * @return
     */
    public RequestStatus applyFallback(String actionType, AuthorizedOperator targetOp) {
        // TODO implement here
        return null;
    }

    /**
     * @return
     */
    public Boolean isOpen() {
        // TODO implement here
        return null;
    }

    /**
     * @param reportingMonth 
     * @return
     */
    public Boolean isIntervention(String reportingMonth) {
        // TODO implement here
        return null;
    }

    /**
     * @param teamName 
     * @param issueType 
     * @return
     */
    public FieldSupportVisit dispatchVisit(String teamName, String issueType) {
        // TODO implement here
        return null;
    }

    /**
     * @param tripId 
     * @param reason 
     * @param points 
     * @return
     */
    public TripContext openInterruption(String tripId, String reason, List<MapLocation> points) {
        // TODO implement here
        return null;
    }

    /**
     * @param aInc 
     * @param aRec 
     * @return
     */
    public Boolean linkEvidence(SafetyIncident aInc, Recording aRec) {
        // TODO implement here
        return null;
    }

    public String getRequestId() { return requestId; }

    public void setRequestId(String requestId) { this.requestId = requestId; }

    public void setRaisedAt(java.time.LocalDateTime raisedAt) { this.raisedAt = raisedAt; }

    public void setAssignedAt(java.time.LocalDateTime assignedAt) { this.assignedAt = assignedAt; }

    public void setLocation(MapLocation location) { this.location = location; }
}
