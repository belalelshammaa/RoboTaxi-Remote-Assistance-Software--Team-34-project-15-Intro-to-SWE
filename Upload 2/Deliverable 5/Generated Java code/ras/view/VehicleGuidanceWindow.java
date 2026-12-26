package ras.view;

import ras.domain.VehicleGuidanceHandler;
import ras.domain.WorkspaceData;
import ras.domain.InstructionType;
import ras.domain.InstructionResult;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class VehicleGuidanceWindow {

    /**
     * Default constructor
     */
    public VehicleGuidanceWindow() {
    }

    /**
     * 
     */
    private VehicleGuidanceHandler vehicleGuidanceHandler;


    /**
     * @param data
     */
    public void displayWorkspace(WorkspaceData data) {
        // TODO implement here
    }

    /**
     * @param videoDelayMs 
     * @param blocked
     */
    public void updateLatencyStatus(Integer videoDelayMs, Boolean blocked) {
        // TODO implement here
    }

    /**
     * @param blocked 
     * @param videoDelayMs
     */
    public void updatePathDrawingControl(Boolean blocked, Integer videoDelayMs) {
        // TODO implement here
    }

    /**
     * @param instructionType 
     * @param pathData
     */
    public void onSubmitInstruction(InstructionType instructionType, String pathData) {
        // TODO implement here
    }

    /**
     * @param accessibilityNeed 
     * @param dropoffLocation
     */
    public void promptAccessibilityModal(String accessibilityNeed, String dropoffLocation) {
        // TODO implement here
    }

    /**
     * @param message
     */
    public void showEndTripBlocked(String message) {
        // TODO implement here
    }

    /**
     * @param result
     */
    public void showInstructionLogged(InstructionResult result) {
        // TODO implement here
    }

    /**
     * @param notes
     */
    public void onResolveRequest(String notes) {
        // TODO implement here
    }

}