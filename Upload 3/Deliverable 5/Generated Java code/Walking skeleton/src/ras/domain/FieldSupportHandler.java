package ras.domain;

import ras.view.FieldSupportWindow;
import ras.view.FieldTeamGateway;
import ras.dataaccess.AssistanceRequestDA;
import ras.dataaccess.ShiftSupervisorDA;
import ras.dataaccess.FieldSupportVisitDA;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class FieldSupportHandler {

    /**
     * Default constructor
     */
    public FieldSupportHandler() {
    }




    /**
     * 
     */
    private FieldSupportWindow fieldSupportWindow;

    /**
     * 
     */
    private FieldTeamGateway fieldTeamGateway;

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
    private FieldSupportVisitDA fieldSupportVisitDA;

    /**
     * @param requestId 
     * @param vehicleId 
     * @param issueType
     */
    public void requestFieldSupport(String requestId, String vehicleId, String issueType) {
        // TODO implement here
    }

}