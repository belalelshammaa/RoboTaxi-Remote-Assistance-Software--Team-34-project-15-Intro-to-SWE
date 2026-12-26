package com.autonomyegypt.ras.domain;

import java.time.LocalDateTime;

public class Recording {
    private String recordingId;
    private final String videoStreamUri;
    private final boolean hasCabinAudio;
    private boolean visibleNoticeDisplayed;
    private final LocalDateTime createdAt;
    private final LocalDateTime expiryDate;
    private boolean legalHold;
    private String legalHoldReason;
    private boolean isDeleted;
    private LocalDateTime stoppedAt;

    public Recording(String videoStreamUri, boolean hasCabinAudio) {
        this.videoStreamUri = videoStreamUri;
        this.hasCabinAudio = hasCabinAudio;
        this.visibleNoticeDisplayed = true;
        this.createdAt = LocalDateTime.now();
        this.expiryDate = this.createdAt.plusDays(30);
        this.legalHold = false;
        this.legalHoldReason = "";
        this.isDeleted = false;
        this.stoppedAt = null;
    }

    public Recording(String recordingId,
                     String videoStreamUri,
                     boolean hasCabinAudio,
                     boolean visibleNoticeDisplayed,
                     LocalDateTime createdAt,
                     LocalDateTime expiryDate,
                     boolean legalHold,
                     String legalHoldReason,
                     boolean isDeleted,
                     LocalDateTime stoppedAt) {
        this.recordingId = recordingId;
        this.videoStreamUri = videoStreamUri;
        this.hasCabinAudio = hasCabinAudio;
        this.visibleNoticeDisplayed = visibleNoticeDisplayed;
        this.createdAt = createdAt;
        this.expiryDate = expiryDate;
        this.legalHold = legalHold;
        this.legalHoldReason = legalHoldReason == null ? "" : legalHoldReason;
        this.isDeleted = isDeleted;
        this.stoppedAt = stoppedAt;
    }

    public void stopRecording() {
        if (this.stoppedAt == null) {
            this.stoppedAt = LocalDateTime.now();
        }
    }

    public boolean isRecordingActive() {
        return this.stoppedAt == null && !this.isDeleted;
    }

    public String getRecordingId() {
        return recordingId;
    }

    public void setRecordingId(String recordingId) {
        this.recordingId = recordingId;
    }

    public String getVideoStreamUri() {
        return videoStreamUri;
    }

    public boolean isHasCabinAudio() {
        return hasCabinAudio;
    }

    public boolean isVisibleNoticeDisplayed() {
        return visibleNoticeDisplayed;
    }

    public void setVisibleNoticeDisplayed(boolean visibleNoticeDisplayed) {
        this.visibleNoticeDisplayed = visibleNoticeDisplayed;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getExpiryDate() {
        return expiryDate;
    }

    public boolean isLegalHold() {
        return legalHold;
    }

    public void setLegalHold(boolean legalHold) {
        this.legalHold = legalHold;
    }

    public String getLegalHoldReason() {
        return legalHoldReason;
    }

    public void setLegalHoldReason(String legalHoldReason) {
        this.legalHoldReason = legalHoldReason == null ? "" : legalHoldReason;
    }

    public boolean isDeleted() {
        return isDeleted;
    }

    public void setDeleted(boolean deleted) {
        isDeleted = deleted;
    }

    public LocalDateTime getStoppedAt() {
        return stoppedAt;
    }
}
