package ras.domain;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class VideoEvidence {

    /**
     * Default constructor
     */
    public VideoEvidence() {
    }

    /**
     * 
     */
    private String evidenceId;

    /**
     * 
     */
    private String fileUri;

    /**
     * 
     */
    private java.time.LocalDateTime capturedAt;

    /**
     * 
     */
    private java.time.LocalDateTime deleteAfter;

    /**
     * 
     */
    private String holdIncidentId;

    /**
     * 
     */
    private AssistanceRequest request;


    /**
     * @return
     */
    public Boolean isOnHold() {
        // TODO implement here
        return null;
    }

}