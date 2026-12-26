package ras.domain;

import ras.view.VehicleInterface;
import ras.view.InCarDisplayWindow;
import ras.dataaccess.TripDA;
import ras.dataaccess.AssistanceRequestDA;
import ras.dataaccess.AuthorizedOperatorDA;
import ras.dataaccess.RecordingDA;
import ras.dataaccess.InstructionDA;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class VehicleGuidanceHandler {

    /**
     * Default constructor
     */
    public VehicleGuidanceHandler() {
    }

    /**
     * 
     */
    private AssistanceRequest currentRequest;

    /**
     * 
     */
    private AuthorizedOperator currentOperator;

    /**
     * 
     */
    private Recording activeRecording;

    /**
     * 
     */
    private Integer hourlyLimit = 12;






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
    private TripDA tripDA;

    /**
     * 
     */
    private AssistanceRequestDA assistanceRequestDA;

    /**
     * 
     */
    private AuthorizedOperatorDA authorizedOperatorDA;

    /**
     * 
     */
    private RecordingDA recordingDA;

    /**
     * 
     */
    private InstructionDA instructionDA;

    /**
     * @return
     */
    public List<AssistanceRequest> getPriorityQueue() {
        // TODO implement here
        return null;
    }

    /**
     * @param requestId 
     * @param operatorId 
     * @return
     */
    public WorkspaceData openAssistanceRequest(String requestId, String operatorId) {
        // TODO implement here
        return null;
    }

    /**
     * @param requestId 
     * @param videoDelayMs 
     * @return
     */
    public Boolean checkVideoDelay(String requestId, Integer videoDelayMs) {
        // TODO implement here
        return null;
    }

    /**
     * @param requestId 
     * @param operatorId 
     * @param instructionType 
     * @param pathData 
     * @return
     */
    public InstructionResult submitInstruction(String requestId, String operatorId, InstructionType instructionType, String pathData) {
        // TODO implement here
        return null;
    }

    /**
     * @param requestId 
     * @param dropoffLocation 
     * @param rampClear 
     * @param laneClear 
     * @param passengerInformed 
     * @return
     */
    public Boolean confirmDropoffSuitability(String requestId, String dropoffLocation, Boolean rampClear, Boolean laneClear, Boolean passengerInformed) {
        // TODO implement here
        return null;
    }

    /**
     * @param requestId 
     * @param operatorId 
     * @param notes 
     * @return
     */
    public ResolutionResult resolveRequest(String requestId, String operatorId, String notes) {
        // TODO implement here
        return null;
    }

}