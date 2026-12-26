package com.autonomyegypt.ras.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AssistanceRequest {
    public static final int MAX_PATH_DRAWING_DELAY_MS = 500;

    private final String requestId;
    private final ProblemType problemType;
    private final PriorityLevel priorityLevel;
    private final double confidenceScore;
    private final LocalDateTime raisedAt;
    private LocalDateTime assignedAt;
    private LocalDateTime resolvedAt;
    private RequestStatus status;
    private final boolean isDangerousStop;
    private int videoDelayMs;
    private boolean pathDrawingBlocked;
    private String resolutionNotes;
    private Vehicle vehicle;
    private Trip trip;
    private AuthorizedOperator operator;
    private final List<Instruction> instructions;
    private Recording recording;

    public AssistanceRequest(String requestId,
                             ProblemType problemType,
                             PriorityLevel priorityLevel,
                             double confidenceScore,
                             LocalDateTime raisedAt,
                             LocalDateTime assignedAt,
                             LocalDateTime resolvedAt,
                             RequestStatus status,
                             boolean isDangerousStop,
                             int videoDelayMs,
                             boolean pathDrawingBlocked,
                             String resolutionNotes,
                             Vehicle vehicle,
                             Trip trip,
                             AuthorizedOperator operator) {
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
        this.pathDrawingBlocked = pathDrawingBlocked || videoDelayMs > MAX_PATH_DRAWING_DELAY_MS;
        this.resolutionNotes = resolutionNotes == null ? "" : resolutionNotes;
        this.vehicle = vehicle;
        this.trip = trip;
        this.operator = operator;
        this.instructions = new ArrayList<>();
    }

    public boolean isAuthorized(AuthorizedOperator candidate) {
        return candidate != null && candidate.canAssist(this);
    }

    public void assignOperator(AuthorizedOperator targetOperator) {
        this.operator = targetOperator;
        if (this.assignedAt == null) {
            this.assignedAt = LocalDateTime.now();
        }
        if (this.status == RequestStatus.PENDING) {
            this.status = RequestStatus.ASSIGNED;
        }
    }

    public boolean updateVideoDelay(int delayMs) {
        this.videoDelayMs = Math.max(0, delayMs);
        this.pathDrawingBlocked = this.videoDelayMs > MAX_PATH_DRAWING_DELAY_MS;
        return this.pathDrawingBlocked;
    }

    public boolean canDrawPath() {
        return !this.pathDrawingBlocked && this.videoDelayMs <= MAX_PATH_DRAWING_DELAY_MS;
    }

    public Recording startRecording(String videoStreamUri, boolean audioConsentGranted) {
        if (this.recording != null && this.recording.isRecordingActive()) {
            return this.recording;
        }
        Recording started = new Recording(videoStreamUri, audioConsentGranted);
        this.recording = started;
        return started;
    }

    public Instruction recordInstruction(AuthorizedOperator actor,
                                         InstructionType instructionType,
                                         String pathData) {
        if (!isAuthorized(actor)) {
            throw new IllegalStateException(
                    "Operator is not authorized to issue instructions for request " + requestId + ".");
        }
        if (instructionType == InstructionType.DRAW_SHORT_PATH && !canDrawPath()) {
            throw new IllegalStateException(
                    "Draw Short Path is blocked because video delay is "
                            + videoDelayMs + " ms (> " + MAX_PATH_DRAWING_DELAY_MS + " ms).");
        }
        if (status == RequestStatus.RESOLVED) {
            throw new IllegalStateException("Request " + requestId + " is already resolved.");
        }
        Instruction instruction = new Instruction(instructionType, pathData, videoDelayMs);
        this.instructions.add(instruction);
        if (instructionType == InstructionType.END_TRIP) {
            this.status = RequestStatus.SAFE_STOP;
        } else {
            this.status = RequestStatus.GUIDANCE_ACTIVE;
        }
        return instruction;
    }

    public void resolve(String notes) {
        this.status = RequestStatus.RESOLVED;
        this.resolvedAt = LocalDateTime.now();
        this.resolutionNotes = notes == null ? "" : notes;
    }

    public String getPassengerLanguage() {
        if (trip == null) {
            return "Arabic";
        }
        return trip.getPassengerLanguage();
    }

    public boolean hasAccessibilityNeed() {
        return trip != null && trip.hasAccessibilityNeed();
    }

    public String getRequestId() {
        return requestId;
    }

    public ProblemType getProblemType() {
        return problemType;
    }

    public PriorityLevel getPriorityLevel() {
        return priorityLevel;
    }

    public double getConfidenceScore() {
        return confidenceScore;
    }

    public LocalDateTime getRaisedAt() {
        return raisedAt;
    }

    public LocalDateTime getAssignedAt() {
        return assignedAt;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public boolean isDangerousStop() {
        return isDangerousStop;
    }

    public int getVideoDelayMs() {
        return videoDelayMs;
    }

    public boolean isPathDrawingBlocked() {
        return pathDrawingBlocked;
    }

    public String getResolutionNotes() {
        return resolutionNotes;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public void setVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
    }

    public Trip getTrip() {
        return trip;
    }

    public void setTrip(Trip trip) {
        this.trip = trip;
    }

    public AuthorizedOperator getAssignedOperator() {
        return operator;
    }

    public AuthorizedOperator getOperator() {
        return operator;
    }

    public List<Instruction> getInstructions() {
        return Collections.unmodifiableList(instructions);
    }

    public void replaceInstructions(List<Instruction> loaded) {
        this.instructions.clear();
        if (loaded != null) {
            this.instructions.addAll(loaded);
        }
    }

    public Recording getRecording() {
        return recording;
    }

    public void setRecording(Recording recording) {
        this.recording = recording;
    }
}
