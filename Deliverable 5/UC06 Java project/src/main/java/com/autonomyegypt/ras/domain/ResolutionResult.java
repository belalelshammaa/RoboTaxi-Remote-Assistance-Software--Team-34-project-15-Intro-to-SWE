package com.autonomyegypt.ras.domain;

public class ResolutionResult {
    private final boolean success;
    private final String requestId;
    private final RequestStatus finalStatus;
    private final String recordingId;
    private final boolean recordingStopped;
    private final String operatorId;
    private final int updatedHourlyInterventionCount;
    private final String message;

    public ResolutionResult(boolean success,
                            String requestId,
                            RequestStatus finalStatus,
                            String recordingId,
                            boolean recordingStopped,
                            String operatorId,
                            int updatedHourlyInterventionCount,
                            String message) {
        this.success = success;
        this.requestId = requestId;
        this.finalStatus = finalStatus;
        this.recordingId = recordingId;
        this.recordingStopped = recordingStopped;
        this.operatorId = operatorId;
        this.updatedHourlyInterventionCount = updatedHourlyInterventionCount;
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getRequestId() {
        return requestId;
    }

    public RequestStatus getFinalStatus() {
        return finalStatus;
    }

    public String getRecordingId() {
        return recordingId;
    }

    public boolean isRecordingStopped() {
        return recordingStopped;
    }

    public String getOperatorId() {
        return operatorId;
    }

    public int getUpdatedHourlyInterventionCount() {
        return updatedHourlyInterventionCount;
    }

    public String getMessage() {
        return message;
    }
}
