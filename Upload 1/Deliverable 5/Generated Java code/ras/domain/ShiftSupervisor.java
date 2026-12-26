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
        // TODO implement here
    }

    /**
     * @return
     */
    public Boolean canAcceptFallback() {
        // TODO implement here
        return null;
    }

}