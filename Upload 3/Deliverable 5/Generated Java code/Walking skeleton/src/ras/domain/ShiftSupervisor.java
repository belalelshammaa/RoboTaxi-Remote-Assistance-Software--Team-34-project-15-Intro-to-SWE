package ras.domain;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class ShiftSupervisor extends AuthorizedOperator {

    /**
     * Default constructor
     */
    public ShiftSupervisor() {
    }

    /**
     * 
     */
    private String supervisionZone;

    /**
     * 
     */
    private Integer escalationLevel;




    /**
     * @param aReq 
     * @return
     */
    public Boolean canAssist(AssistanceRequest aReq) {
        // TODO implement here
        return null;
    }

    /**
     * @param requestId 
     * @param location 
     * @param reason
     */
    public void receiveAlert(String requestId, String location, String reason) {
        // The skeleton only shows that the message arrives.
        System.out.println("[domain] " + getFullName() + " receives the alert for " + requestId + " at " + location + ": " + reason);
    }

    /**
     * @return
     */
    public Boolean canAcceptFallback() {
        // TODO implement here
        return null;
    }

}