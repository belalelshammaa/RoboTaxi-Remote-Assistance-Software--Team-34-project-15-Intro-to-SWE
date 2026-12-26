package ras.domain;

import ras.view.VehicleInterface;
import ras.view.InCarDisplayWindow;
import ras.dataaccess.MapLocationDA;
import ras.dataaccess.TripDA;
import ras.dataaccess.AssistanceRequestDA;
import ras.dataaccess.VehicleDA;
import ras.dataaccess.ShiftSupervisorDA;
import ras.dataaccess.RemoteAssistantDA;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class AssistanceRequestHandler {

    /**
     * Default constructor
     */
    public AssistanceRequestHandler() {
    }

    /**
     * 
     */
    private List<AssistanceRequest> waitingRequests;

    /**
     * 
     */
    private Integer hourlyLimit;





    /**
     * 
     */
    private VehicleInterface vehicleInterface;

    /**
     * 
     */
    private InCarDisplayWindow inCarDisplayWindow;

    /**
     * 
     */
    private MapLocationDA mapLocationDA;

    /**
     * 
     */
    private TripDA tripDA;

    /**
     * 
     */
    private AssistanceRequestDA assistanceRequestDA;

    /**
     * 
     */
    private VehicleDA vehicleDA;

    /**
     * 
     */
    private ShiftSupervisorDA shiftSupervisorDA;

    /**
     * 
     */
    private RemoteAssistantDA remoteAssistantDA;

    /**
     * @param vehicleId 
     * @param location 
     * @param cameraViews 
     * @param problemType 
     * @param confidenceScore
     */
    public void submitAssistanceRequest(String vehicleId, String location, String[] cameraViews, ProblemType problemType, Double confidenceScore) {
        // TODO implement here
    }

    /**
     * @param aReq 
     * @return
     */
    private Integer queueByPriority(AssistanceRequest aReq) {
        // TODO implement here
        return null;
    }

    /**
     * @param anAssistant
     */
    private void assignNextRequest(RemoteAssistant anAssistant) {
        // TODO implement here
    }

}