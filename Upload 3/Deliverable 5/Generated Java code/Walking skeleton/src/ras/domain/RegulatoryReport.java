package ras.domain;

import java.io.*;
import java.util.*;

/**
 * 
 */
public abstract class RegulatoryReport {

    /**
     * Default constructor
     */
    public RegulatoryReport() {
    }

    /**
     * 
     */
    private String reportId;

    /**
     * 
     */
    private java.time.LocalDateTime generatedAt;

    /**
     * 
     */
    private java.time.LocalDateTime submittedAt;

    /**
     * 
     */
    private SubmissionStatus submissionStatus = SubmissionStatus.Draft;

    /**
     * 
     */
    private String externalReferenceNo;

    /**
     * @return
     */
    public Boolean approve() {
        // TODO implement here
        return null;
    }

    /**
     * @param submissionTimestamp 
     * @param externalReferenceNo
     */
    public void recordSubmission(java.time.LocalDateTime submissionTimestamp, String externalReferenceNo) {
        // TODO implement here
    }

    /**
     * @return
     */
    public SubmissionStatus getSubmissionStatus() {
        // TODO implement here
        return null;
    }

}