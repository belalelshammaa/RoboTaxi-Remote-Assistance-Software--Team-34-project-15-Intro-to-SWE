package ras.domain;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class InterruptionResult {

    /**
     * Default constructor
     */
    public InterruptionResult() {
    }

    /**
     * 
     */
    private String tripId;

    /**
     * 
     */
    private String refundId;

    /**
     * 
     */
    private Double cancelledFare;

    /**
     * 
     */
    private Double newFare;

    /**
     * 
     */
    private java.time.LocalDateTime endTime;

    /**
     * 
     */
    private String dropOffLocation;

    /**
     * 
     */
    private String replacementTripId;

    /**
     * 
     */
    private String replacementVehicleId;

    /**
     * 
     */
    private Integer etaMinutes;

    /**
     * 
     */
    private String cxEscalationId;

}