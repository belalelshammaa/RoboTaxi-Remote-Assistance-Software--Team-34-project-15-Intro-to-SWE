package com.autonomyegypt.ras.domain;

public class InstructionResult {
    private final boolean success;
    private final String message;
    private final Instruction instruction;
    private final boolean blockedByLatency;
    private final boolean blockedByAccessibility;
    private final boolean blockedByAuthorization;
    private final boolean vehicleAcknowledged;
    private final int videoDelayMs;
    private final RequestStatus updatedStatus;

    private InstructionResult(boolean success,
                              String message,
                              Instruction instruction,
                              boolean blockedByLatency,
                              boolean blockedByAccessibility,
                              boolean blockedByAuthorization,
                              boolean vehicleAcknowledged,
                              int videoDelayMs,
                              RequestStatus updatedStatus) {
        this.success = success;
        this.message = message;
        this.instruction = instruction;
        this.blockedByLatency = blockedByLatency;
        this.blockedByAccessibility = blockedByAccessibility;
        this.blockedByAuthorization = blockedByAuthorization;
        this.vehicleAcknowledged = vehicleAcknowledged;
        this.videoDelayMs = videoDelayMs;
        this.updatedStatus = updatedStatus;
    }

    public static InstructionResult accepted(Instruction instruction,
                                             boolean vehicleAcknowledged,
                                             int videoDelayMs,
                                             RequestStatus updatedStatus,
                                             String message) {
        return new InstructionResult(true, message, instruction,
                false, false, false, vehicleAcknowledged, videoDelayMs, updatedStatus);
    }

    public static InstructionResult blockedLatency(int videoDelayMs, RequestStatus status, String message) {
        return new InstructionResult(false, message, null,
                true, false, false, false, videoDelayMs, status);
    }

    public static InstructionResult blockedAccessibility(int videoDelayMs, RequestStatus status, String message) {
        return new InstructionResult(false, message, null,
                false, true, false, false, videoDelayMs, status);
    }

    public static InstructionResult blockedAuth(int videoDelayMs, RequestStatus status, String message) {
        return new InstructionResult(false, message, null,
                false, false, true, false, videoDelayMs, status);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public Instruction getInstruction() {
        return instruction;
    }

    public boolean isBlockedByLatency() {
        return blockedByLatency;
    }

    public boolean isBlockedByAccessibility() {
        return blockedByAccessibility;
    }

    public boolean isBlockedByAuthorization() {
        return blockedByAuthorization;
    }

    public boolean isVehicleAcknowledged() {
        return vehicleAcknowledged;
    }

    public int getVideoDelayMs() {
        return videoDelayMs;
    }

    public RequestStatus getUpdatedStatus() {
        return updatedStatus;
    }
}
