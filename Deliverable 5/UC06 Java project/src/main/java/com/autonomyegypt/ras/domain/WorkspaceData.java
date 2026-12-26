package com.autonomyegypt.ras.domain;

import java.util.Collections;
import java.util.List;

public class WorkspaceData {
    private final AssistanceRequest request;
    private final Vehicle vehicle;
    private final Trip trip;
    private final Passenger passenger;
    private final AuthorizedOperator operator;
    private final Recording recording;
    private final List<Instruction> instructions;
    private final boolean audioRecordingActive;
    private final boolean pathDrawingBlocked;
    private final String passengerLanguage;
    private final boolean accessibilityRequired;
    private final String noticeMessage;

    public WorkspaceData(AssistanceRequest request,
                         AuthorizedOperator operator,
                         Recording recording,
                         List<Instruction> instructions,
                         String noticeMessage) {
        this.request = request;
        this.vehicle = request.getVehicle();
        this.trip = request.getTrip();
        this.passenger = this.trip != null ? this.trip.getPassenger() : null;
        this.operator = operator;
        this.recording = recording;
        this.instructions = instructions == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(instructions);
        this.audioRecordingActive = recording != null && recording.isHasCabinAudio();
        this.pathDrawingBlocked = !request.canDrawPath();
        this.passengerLanguage = request.getPassengerLanguage();
        this.accessibilityRequired = request.hasAccessibilityNeed();
        this.noticeMessage = noticeMessage == null ? "" : noticeMessage;
    }

    public AssistanceRequest getRequest() {
        return request;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public Trip getTrip() {
        return trip;
    }

    public Passenger getPassenger() {
        return passenger;
    }

    public AuthorizedOperator getOperator() {
        return operator;
    }

    public Recording getRecording() {
        return recording;
    }

    public List<Instruction> getInstructions() {
        return instructions;
    }

    public boolean isAudioRecordingActive() {
        return audioRecordingActive;
    }

    public boolean isPathDrawingBlocked() {
        return pathDrawingBlocked;
    }

    public String getPassengerLanguage() {
        return passengerLanguage;
    }

    public boolean isAccessibilityRequired() {
        return accessibilityRequired;
    }

    public String getNoticeMessage() {
        return noticeMessage;
    }
}
