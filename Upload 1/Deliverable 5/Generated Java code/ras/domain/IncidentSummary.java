package ras.domain;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class IncidentSummary {

    /**
     * Default constructor
     */
    public IncidentSummary() {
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
    private java.time.LocalDateTime occurredAt;

    /**
     * 
     */
    private Boolean dangerousStop;

}