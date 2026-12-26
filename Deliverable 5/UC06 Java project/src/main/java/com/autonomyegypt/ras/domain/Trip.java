package com.autonomyegypt.ras.domain;

import java.time.LocalDateTime;

public class Trip {
    private final String tripId;
    private final String pickupLocation;
    private String dropoffLocation;
    private final LocalDateTime startTime;
    private LocalDateTime endTime;
    private double distanceKm;
    private double fareAmount;
    private TripStatus status;
    private boolean accessibleDropoffConfirmed;
    private final boolean audioRecordingConsent;
    private String interruptionReason;
    private final Passenger passenger;

    public Trip(String tripId,
                String pickupLocation,
                String dropoffLocation,
                LocalDateTime startTime,
                LocalDateTime endTime,
                double distanceKm,
                double fareAmount,
                TripStatus status,
                boolean accessibleDropoffConfirmed,
                boolean audioRecordingConsent,
                Passenger passenger) {
        this.tripId = tripId;
        this.pickupLocation = pickupLocation;
        this.dropoffLocation = dropoffLocation;
        this.startTime = startTime;
        this.endTime = endTime;
        this.distanceKm = distanceKm;
        this.fareAmount = fareAmount;
        this.status = status;
        this.accessibleDropoffConfirmed = accessibleDropoffConfirmed;
        this.audioRecordingConsent = audioRecordingConsent;
        this.passenger = passenger;
        this.interruptionReason = "";
    }

    public boolean hasAudioConsent() {
        return audioRecordingConsent;
    }

    public boolean hasAccessibilityNeed() {
        return passenger != null && passenger.hasAccessibilityNeed();
    }

    public boolean confirmAccessibleDropoff(String confirmedDropoffLocation) {
        if (confirmedDropoffLocation != null && !confirmedDropoffLocation.isBlank()) {
            this.dropoffLocation = confirmedDropoffLocation;
        }
        this.accessibleDropoffConfirmed = true;
        return accessibleDropoffConfirmed;
    }

    public boolean isAccessibleDropoffConfirmed() {
        return accessibleDropoffConfirmed;
    }

    public void markInterrupted(String reason) {
        this.status = TripStatus.INTERRUPTED;
        this.interruptionReason = reason == null ? "" : reason;
        this.endTime = LocalDateTime.now();
    }

    public String getPassengerLanguage() {
        if (passenger == null) {
            return "Arabic";
        }
        return passenger.getPreferredLanguage();
    }

    public String getTripId() {
        return tripId;
    }

    public String getPickupLocation() {
        return pickupLocation;
    }

    public String getDropoffLocation() {
        return dropoffLocation;
    }

    public void setDropoffLocation(String dropoffLocation) {
        this.dropoffLocation = dropoffLocation;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public double getFareAmount() {
        return fareAmount;
    }

    public TripStatus getStatus() {
        return status;
    }

    public String getInterruptionReason() {
        return interruptionReason;
    }

    public void setInterruptionReason(String interruptionReason) {
        this.interruptionReason = interruptionReason == null ? "" : interruptionReason;
    }

    public Passenger getPassenger() {
        return passenger;
    }
}
