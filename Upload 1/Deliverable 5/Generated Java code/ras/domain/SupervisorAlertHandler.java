package ras.domain;

import ras.view.SupervisorAlertWindow;
import ras.dataaccess.AssistanceRequestDA;
import ras.dataaccess.ShiftSupervisorDA;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class SupervisorAlertHandler {

    /**
     * Default constructor
     */
    public SupervisorAlertHandler() {
    }

    /**
     * 
     */
    private Integer alertAfterSeconds = 20;

    /**
     * 
     */
    private List<String> alertedRequestIds;



    /**
     * 
     */
    private SupervisorAlertWindow supervisorAlertWindow;

    /**
     * 
     */
    private AssistanceRequestDA assistanceRequestDA;

    /**
     * 
     */
    private ShiftSupervisorDA shiftSupervisorDA;

    /**
     * 
     */
    public void checkWaitingRequests() {
        // TODO implement here
    }

}