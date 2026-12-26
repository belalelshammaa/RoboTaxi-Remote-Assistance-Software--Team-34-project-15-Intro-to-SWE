package ras.domain;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class EmergencyCall {

    /**
     * Default constructor
     */
    public EmergencyCall() {
    }

    /**
     * 
     */
    private String callId;

    /**
     * 
     */
    private String serviceType;

    /**
     * 
     */
    private java.time.LocalDateTime calledAt;

    /**
     * 
     */
    private Integer etaMinutes;

    /**
     * 
     */
    private CallStatus status = CallStatus.Requested;


    /**
     * @param eta
     */
    public void recordDispatch(Integer eta) {
        // TODO implement here
    }

}