package ras.domain;

import ras.view.ShiftHandoverWindow;
import ras.dataaccess.VehicleDA;
import ras.dataaccess.AssistanceRequestDA;
import ras.dataaccess.BreakDA;
import ras.dataaccess.AuthorizedOperatorDA;
import ras.dataaccess.ShiftDA;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class ShiftHandoverHandler {

    /**
     * Default constructor
     */
    public ShiftHandoverHandler() {
    }

    /**
     * 
     */
    private Shift outgoingShift;

    /**
     * 
     */
    private List<AssistanceRequest> openCases;




    /**
     * 
     */
    private ShiftHandoverWindow shiftHandoverWindow;

    /**
     * 
     */
    private VehicleDA vehicleDA;

    /**
     * 
     */
    private AssistanceRequestDA assistanceRequestDA;

    /**
     * 
     */
    private BreakDA breakDA;

    /**
     * 
     */
    private AuthorizedOperatorDA authorizedOperatorDA;

    /**
     * 
     */
    private ShiftDA shiftDA;

    /**
     * @param shiftId 
     * @param openCaseNotes 
     * @return
     */
    public List<HandoverCaseSummary> submitHandoverSummary(String shiftId, String openCaseNotes) {
        // TODO implement here
        return null;
    }

    /**
     * @param requestId 
     * @param incomingAssistantId 
     * @return
     */
    public Boolean acknowledgeHandover(String requestId, String incomingAssistantId) {
        // TODO implement here
        return null;
    }

    /**
     * @param requestId 
     * @param actionType 
     * @param targetAssistantId 
     * @return
     */
    public RequestStatus assignFallbackAction(String requestId, String actionType, String targetAssistantId) {
        // TODO implement here
        return null;
    }

}