package ras.domain;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class DangerousStopCase {

    /**
     * Default constructor
     */
    public DangerousStopCase() {
    }

    /**
     * 
     */
    private String caseId;

    /**
     * 
     */
    private String location;

    /**
     * 
     */
    private java.time.LocalDateTime savedAt;

    /**
     * 
     */
    private ReviewStatus reviewStatus = ReviewStatus.Open;

    /**
     * 
     */
    private AssistanceRequest request;

    /**
     * 
     */
    private List<ReviewFinding> findings;



    /**
     * 
     */
    public void markReviewed() {
        // TODO implement here
    }

}