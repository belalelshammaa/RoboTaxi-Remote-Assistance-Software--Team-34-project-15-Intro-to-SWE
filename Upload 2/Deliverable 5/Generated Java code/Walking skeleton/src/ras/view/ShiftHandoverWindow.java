package ras.view;

import ras.domain.ShiftHandoverHandler;
import ras.domain.HandoverCaseSummary;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class ShiftHandoverWindow {

    /**
     * Default constructor
     */
    public ShiftHandoverWindow() {
    }

    /**
     * 
     */
    private ShiftHandoverHandler shiftHandoverHandler;


    /**
     * @param shiftId 
     * @param notes
     */
    public void openHandover(String shiftId, String notes) {
        // TODO implement here
    }

    /**
     * @param summary
     */
    public void showOpenCase(HandoverCaseSummary summary) {
        // TODO implement here
    }

    /**
     * @param requestId 
     * @param incomingAssistantId
     */
    public void confirmAcknowledge(String requestId, String incomingAssistantId) {
        // TODO implement here
    }

    /**
     * @param requestId 
     * @param actionType 
     * @param targetAssistantId
     */
    public void chooseFallback(String requestId, String actionType, String targetAssistantId) {
        // TODO implement here
    }

    /**
     * @param requestId 
     * @param reason
     */
    public void showShortageAlert(String requestId, String reason) {
        // TODO implement here
    }

    /**
     * @param activeAssistants 
     * @param activeVehicles
     */
    public void showRatioWarning(Integer activeAssistants, Integer activeVehicles) {
        // TODO implement here
    }

    /**
     * @param shiftId 
     * @param transferredCount 
     * @param shiftClosed
     */
    public void showHandoverCompleted(String shiftId, Integer transferredCount, Boolean shiftClosed) {
        // TODO implement here
    }

}