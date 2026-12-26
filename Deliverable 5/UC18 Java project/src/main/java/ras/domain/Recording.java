package ras.domain;

import java.time.LocalDateTime;

public class Recording {

    private final String recordingId;
    private final String videoStreamUri;
    private final Boolean hasCabinAudio;
    private final Boolean visibleNoticeDisplayed;
    private final LocalDateTime createdAt;
    private final LocalDateTime expiryDate;
    private Boolean legalHold;
    private String legalHoldReason;
    private final Boolean isDeleted;

    public Recording(String recordingId, String videoStreamUri, Boolean hasCabinAudio, Boolean visibleNoticeDisplayed,
                     LocalDateTime createdAt, LocalDateTime expiryDate, Boolean legalHold, String legalHoldReason, Boolean isDeleted) {
        this.recordingId = recordingId;
        this.videoStreamUri = videoStreamUri;
        this.hasCabinAudio = hasCabinAudio;
        this.visibleNoticeDisplayed = visibleNoticeDisplayed;
        this.createdAt = createdAt;
        this.expiryDate = expiryDate;
        this.legalHold = legalHold;
        this.legalHoldReason = legalHoldReason;
        this.isDeleted = isDeleted;
    }

    /** A recording on legal hold is skipped by the 30-day deletion (FR-20, FR-25). */
    public void placeLegalHold(String incidentId) {
        if (isDeleted) throw new IllegalStateException("Recording " + recordingId + " was already deleted.");
        legalHold = true;
        legalHoldReason = "Evidence for incident " + incidentId;
    }

    public String getRecordingId() { return recordingId; }
    public String getVideoStreamUri() { return videoStreamUri; }
    public Boolean hasCabinAudio() { return hasCabinAudio; }
    public Boolean isVisibleNoticeDisplayed() { return visibleNoticeDisplayed; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getExpiryDate() { return expiryDate; }
    public Boolean isLegalHold() { return legalHold; }
    public String getLegalHoldReason() { return legalHoldReason; }
    public Boolean isDeleted() { return isDeleted; }
}
