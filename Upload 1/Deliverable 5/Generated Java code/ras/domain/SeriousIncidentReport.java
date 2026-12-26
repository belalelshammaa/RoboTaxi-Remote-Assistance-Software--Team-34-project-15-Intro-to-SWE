package ras.domain;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class SeriousIncidentReport extends RegulatoryReport {

    /**
     * Default constructor
     */
    public SeriousIncidentReport() {
    }

    /**
     * 
     */
    private java.time.LocalDateTime deadlineAt;

    /**
     * 
     */
    private Boolean isOverdue = false;


    /**
     * @param now 
     * @return
     */
    public Boolean checkOverdue(java.time.LocalDateTime now) {
        // TODO implement here
        return null;
    }

}