package ras.domain;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class Recording {

    /**
     * Default constructor
     */
    public Recording() {
    }

    /**
     * 
     */
    private String recordingId;

    /**
     * 
     */
    private String videoStreamUri;

    /**
     * 
     */
    private Boolean hasCabinAudio = false;

    /**
     * 
     */
    private RecordingMode mode = RecordingMode.VideoOnly;

    /**
     * 
     */
    private Boolean visibleNoticeDisplayed = false;

    /**
     * 
     */
    private java.time.LocalDateTime createdAt;

    /**
     * 
     */
    private java.time.LocalDateTime stoppedAt;

    /**
     * 
     */
    private java.time.LocalDateTime expiryDate;

    /**
     * 
     */
    private Boolean legalHold = false;

    /**
     * 
     */
    private String legalHoldReason;

    /**
     * 
     */
    private Boolean isDeleted = false;



    /**
     * @param videoStreamUri 
     * @param audioConsent
     */
    public Recording(String videoStreamUri, Boolean audioConsent) {
        // TODO implement here
    }

    /**
     * 
     */
    public void stopRecording() {
        // TODO implement here
    }

    /**
     * @param incidentId
     */
    public void placeLegalHold(String incidentId) {
        // TODO implement here
    }

}