package ras.domain;

import ras.view.RecordingNoticeBanner;
import ras.dataaccess.AssistanceRequestDA;
import ras.dataaccess.ConsentRecordDA;
import ras.dataaccess.TripDA;
import ras.dataaccess.RecordingDA;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class RecordingConsentController {

    /**
     * Default constructor
     */
    public RecordingConsentController() {
    }


    /**
     * 
     */
    private RecordingNoticeBanner recordingNoticeBanner;

    /**
     * 
     */
    private AssistanceRequestDA assistanceRequestDA;

    /**
     * 
     */
    private ConsentRecordDA consentRecordDA;

    /**
     * 
     */
    private TripDA tripDA;

    /**
     * 
     */
    private RecordingDA recordingDA;

    /**
     * @param passengerId 
     * @param tripId 
     * @param audioGranted
     */
    public void submitConsent(String passengerId, String tripId, Boolean audioGranted) {
        // TODO implement here
    }

    /**
     * @param requestId 
     * @return
     */
    public RecordingMode getRecordingMode(String requestId) {
        // TODO implement here
        return null;
    }

    /**
     * @param requestId
     */
    public void startRecording(String requestId) {
        // TODO implement here
    }

    /**
     * @param requestId
     */
    public void stopRecording(String requestId) {
        // TODO implement here
    }

}