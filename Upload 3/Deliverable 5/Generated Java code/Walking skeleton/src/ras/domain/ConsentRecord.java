package ras.domain;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class ConsentRecord {

    /**
     * Default constructor
     */
    public ConsentRecord() {
    }

    /**
     * 
     */
    private String consentId;

    /**
     * 
     */
    private Boolean audioGranted = false;

    /**
     * 
     */
    private java.time.LocalDateTime decidedAt;

    /**
     * 
     */
    private Trip trip;


}