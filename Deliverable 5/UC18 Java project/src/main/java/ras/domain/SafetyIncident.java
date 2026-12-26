package ras.domain;

import java.time.LocalDateTime;

public class SafetyIncident {

    private final String incidentId;
    private final IncidentSeverity severity;
    private final String description;
    private final LocalDateTime occurredAt;
    private final Boolean emergencyServicesCalled;
    private final ReviewStatus reviewStatus;
    private final String reviewNotes;

    public SafetyIncident(String incidentId, IncidentSeverity severity, String description, LocalDateTime occurredAt,
                          Boolean emergencyServicesCalled, ReviewStatus reviewStatus, String reviewNotes) {
        this.incidentId = incidentId;
        this.severity = severity;
        this.description = description;
        this.occurredAt = occurredAt;
        this.emergencyServicesCalled = emergencyServicesCalled;
        this.reviewStatus = reviewStatus;
        this.reviewNotes = reviewNotes;
    }

    public String getIncidentId() { return incidentId; }

    public IncidentSeverity getSeverity() { return severity; }
    public String getDescription() { return description; }
    public LocalDateTime getOccurredAt() { return occurredAt; }
    public Boolean isEmergencyServicesCalled() { return emergencyServicesCalled; }
    public ReviewStatus getReviewStatus() { return reviewStatus; }
    public String getReviewNotes() { return reviewNotes; }
}
