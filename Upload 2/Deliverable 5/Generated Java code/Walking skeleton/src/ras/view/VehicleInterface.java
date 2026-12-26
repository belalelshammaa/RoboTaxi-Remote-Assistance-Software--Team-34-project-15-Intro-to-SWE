package ras.view;

import ras.domain.AssistanceRequestHandler;
import ras.domain.ProblemType;
import ras.domain.PriorityLevel;
import ras.domain.InstructionType;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class VehicleInterface {

    /**
     * Default constructor
     */
    public VehicleInterface() {
    }

    /**
     * 
     */
    private AssistanceRequestHandler assistanceRequestHandler;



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
     * @param requestId 
     * @param priorityLevel
     */
    public void acknowledgeRequest(String requestId, PriorityLevel priorityLevel) {
        // TODO implement here
    }

    /**
     * @param requestId 
     * @param assistantId
     */
    public void assignAssistant(String requestId, String assistantId) {
        // TODO implement here
    }

    /**
     * @param requestId 
     * @param queuePosition
     */
    public void queueRequestByPriority(String requestId, Integer queuePosition) {
        // TODO implement here
    }

    /**
     * @param vehicleId 
     * @param requestId
     */
    public void commandSafeStop(String vehicleId, String requestId) {
        // TODO implement here
    }

    /**
     * @param vehicleId 
     * @param instructionType 
     * @param pathData 
     * @return
     */
    public Boolean sendInstruction(String vehicleId, InstructionType instructionType, String pathData) {
        // TODO implement here
        return null;
    }

}