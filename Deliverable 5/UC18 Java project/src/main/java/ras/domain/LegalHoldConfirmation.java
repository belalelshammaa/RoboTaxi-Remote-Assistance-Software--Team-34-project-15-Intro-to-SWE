package ras.domain;

/** legalHoldConfirmation in the sequence diagram. */
public record LegalHoldConfirmation(String incidentId, String recordingId, Boolean retentionOverride) { }
