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

    public SupervisorAlertHandler(SupervisorAlertWindow supervisorAlertWindow, AssistanceRequestDA assistanceRequestDA, ShiftSupervisorDA shiftSupervisorDA) {
        this.supervisorAlertWindow = supervisorAlertWindow;
        this.assistanceRequestDA = assistanceRequestDA;
        this.shiftSupervisorDA = shiftSupervisorDA;
    }

    /**
     * 
     */
    private Integer alertAfterSeconds = 20;

    /**
     * 
     */
    private List<String> alertedRequestIds = new ArrayList<>();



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
        for (AssistanceRequest aReq : assistanceRequestDA.findWaitingRequests(alertAfterSeconds)) {
            String requestId = aReq.getRequestId();
            if (!aReq.isUnassigned() || alertedRequestIds.contains(requestId)) continue;
            Integer waitingSeconds = aReq.getWaitingSeconds(java.time.LocalDateTime.now());
            String location = aReq.getLocation();
            ShiftSupervisor aSup = shiftSupervisorDA.findSupervisorOnDuty();
            if (aSup != null) aSup.receiveAlert(requestId, location, "No assistant after " + alertAfterSeconds + " seconds");
            supervisorAlertWindow.showAlert(requestId, location, waitingSeconds);
            alertedRequestIds.add(requestId);
        }
    }

}