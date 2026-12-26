package ras.domain;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class FieldSupportVisit {

    /**
     * Default constructor
     */
    public FieldSupportVisit() {
    }

    /**
     * 
     */
    private String visitId;

    /**
     * 
     */
    private String teamName;

    /**
     * 
     */
    private String issueType;

    /**
     * 
     */
    private java.time.LocalDateTime dispatchedAt;

    /**
     * 
     */
    private java.time.LocalDateTime resolvedAt;

    /**
     * 
     */
    private VisitStatus status;


    /**
     * @param teamName 
     * @param issueType
     */
    public FieldSupportVisit(String teamName, String issueType) {
        // TODO implement here
    }

}