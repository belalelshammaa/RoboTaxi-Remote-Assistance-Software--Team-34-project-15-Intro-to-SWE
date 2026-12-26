package ras.domain;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class TripContext {

    /**
     * Default constructor
     */
    public TripContext() {
    }

    /**
     * 
     */
    private String tripId;

    /**
     * 
     */
    private String vehicleId;

    /**
     * 
     */
    private String passengerName;

    /**
     * 
     */
    private String passengerLanguage;

    /**
     * 
     */
    private String accessibilityNeed;

    /**
     * 
     */
    private Double fareAmount;

    /**
     * 
     */
    private String reason;

    /**
     * 
     */
    private List<SafeStop> safeStops;

    /**
     * 
     */
    private Boolean dangerousStop;

}