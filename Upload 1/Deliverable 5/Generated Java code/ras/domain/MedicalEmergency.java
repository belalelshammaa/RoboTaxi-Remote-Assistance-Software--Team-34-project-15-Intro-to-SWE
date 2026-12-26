package ras.domain;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class MedicalEmergency {

    /**
     * Default constructor
     */
    public MedicalEmergency() {
    }

    /**
     * 
     */
    private String emergencyId;

    /**
     * 
     */
    private EmergencySource source;

    /**
     * 
     */
    private String conditionNote;

    /**
     * 
     */
    private EmergencyStatus status = EmergencyStatus.Open;

    /**
     * 
     */
    private java.time.LocalDateTime reportedAt;

    /**
     * 
     */
    private java.time.LocalDateTime closedAt;

    /**
     * 
     */
    private String outcome;

    /**
     * 
     */
    private AssistanceRequest request;

    /**
     * 
     */
    private List<EmergencyCall> calls;



    /**
     * @param outcome
     */
    public void close(String outcome) {
        // TODO implement here
    }

}