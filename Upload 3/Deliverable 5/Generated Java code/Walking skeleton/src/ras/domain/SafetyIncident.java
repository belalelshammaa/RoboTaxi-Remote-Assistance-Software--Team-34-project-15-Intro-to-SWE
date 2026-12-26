package ras.domain;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class SafetyIncident {

    /**
     * Default constructor
     */
    public SafetyIncident() {
    }

    /**
     * 
     */
    private String incidentId;

    /**
     * 
     */
    private IncidentSeverity severity;

    /**
     * 
     */
    private String description;

    /**
     * 
     */
    private java.time.LocalDateTime occurredAt;

    /**
     * 
     */
    private Boolean emergencyServicesCalled = false;

    /**
     * 
     */
    private ReviewStatus reviewStatus = ReviewStatus.Open;

    /**
     * 
     */
    private String reviewNotes;

    /**
     * 
     */
    private Boolean dangerousStop = false;

    /**
     * 
     */
    private SeriousIncidentReport seriousReport;




    /**
     * @return
     */
    public String getIncidentId() {
        // TODO implement here
        return "";
    }

    /**
     * @param now 
     * @return
     */
    public Boolean isReportOverdue(java.time.LocalDateTime now) {
        // TODO implement here
        return null;
    }

    /**
     * @return
     */
    public IncidentSummary getSummary() {
        // TODO implement here
        return null;
    }

}