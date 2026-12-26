package ras.domain;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class MonthlyReport extends RegulatoryReport {

    /**
     * Default constructor
     */
    public MonthlyReport() {
    }

    /**
     * 
     */
    private String reportingMonth;

    /**
     * 
     */
    private Double totalDistanceKm = 0.0;

    /**
     * 
     */
    private Integer totalInterventions = 0;

    /**
     * 
     */
    private Double interventionsPer1000Km = 0.0;

    /**
     * 
     */
    private Integer incidentCount = 0;

    /**
     * 
     */
    private List<SafetyIncident> incidents;





    /**
     * @param reportingMonth 
     * @param reportingYear
     */
    public MonthlyReport(Integer reportingMonth, Integer reportingYear) {
        // TODO implement here
    }

    /**
     * @param trips 
     * @param requests 
     * @param incidents 
     * @return
     */
    public Boolean compile(List<Trip> trips, List<AssistanceRequest> requests, List<SafetyIncident> incidents) {
        // TODO implement here
        return null;
    }

    /**
     * @return
     */
    public ReportDraft getDraft() {
        // TODO implement here
        return null;
    }

    /**
     * @param incidentId 
     * @return
     */
    public IncidentSummary getIncidentSummary(String incidentId) {
        // TODO implement here
        return null;
    }

    /**
     * @param exportFormat 
     * @return
     */
    public String getExportContent(String exportFormat) {
        // TODO implement here
        return "";
    }

}