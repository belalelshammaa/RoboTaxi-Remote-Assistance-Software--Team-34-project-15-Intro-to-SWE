package ras.domain;

import ras.dataaccess.MonthlyReportDA;
import ras.dataaccess.SafetyIncidentDA;
import ras.dataaccess.AssistanceRequestDA;
import ras.dataaccess.TripDA;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class RegulatoryReportHandler {

    /**
     * Default constructor
     */
    public RegulatoryReportHandler() {
    }

    /**
     * 
     */
    private MonthlyReport currentReport;



    /**
     * 
     */
    private MonthlyReportDA monthlyReportDA;

    /**
     * 
     */
    private SafetyIncidentDA safetyIncidentDA;

    /**
     * 
     */
    private AssistanceRequestDA assistanceRequestDA;

    /**
     * 
     */
    private TripDA tripDA;

    /**
     * @param reportingMonth 
     * @param reportingYear 
     * @return
     */
    public ReportDraft requestMonthlyRegulatoryReport(Integer reportingMonth, Integer reportingYear) {
        // TODO implement here
        return null;
    }

    /**
     * @param reportId 
     * @param incidentId 
     * @return
     */
    public IncidentSummary getIncidentSummary(String reportId, String incidentId) {
        // TODO implement here
        return null;
    }

    /**
     * @param reportId 
     * @param exportFormat 
     * @return
     */
    public String approveAndExportReport(String reportId, String exportFormat) {
        // TODO implement here
        return "";
    }

    /**
     * @param reportId 
     * @param submissionTimestamp 
     * @param externalReferenceNo 
     * @return
     */
    public SubmissionStatus recordExternalSubmission(String reportId, java.time.LocalDateTime submissionTimestamp, String externalReferenceNo) {
        // TODO implement here
        return null;
    }

}