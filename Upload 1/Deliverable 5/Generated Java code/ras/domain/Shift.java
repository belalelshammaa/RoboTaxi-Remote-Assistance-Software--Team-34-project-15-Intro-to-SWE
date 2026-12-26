package ras.domain;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class Shift {

    /**
     * Default constructor
     */
    public Shift() {
    }

    /**
     * 
     */
    private String shiftId;

    /**
     * 
     */
    private java.time.LocalDateTime startTime;

    /**
     * 
     */
    private java.time.LocalDateTime endTime;

    /**
     * 
     */
    private Integer totalInterventions = 0;

    /**
     * 
     */
    private String handoverNotes;

    /**
     * 
     */
    private java.time.LocalDateTime handoverAcknowledgedAt;

    /**
     * 
     */
    private ReviewStatus reviewStatus = ReviewStatus.Open;

    /**
     * 
     */
    private List<AssistanceRequest> openRequests;

    /**
     * 
     */
    private Boolean shiftClosed = false;



    /**
     * @param notes 
     * @param openCases 
     * @return
     */
    public List<HandoverCaseSummary> prepareHandover(String notes, List<AssistanceRequest> openCases) {
        // TODO implement here
        return null;
    }

    /**
     * @param activeAssistants 
     * @param activeVehicles 
     * @return
     */
    public Boolean checkRatioCompliance(Integer activeAssistants, Integer activeVehicles) {
        // TODO implement here
        return null;
    }

    /**
     * @param requestId 
     * @param incomingOp 
     * @return
     */
    public java.time.LocalDateTime transferCase(String requestId, AuthorizedOperator incomingOp) {
        // TODO implement here
        return null;
    }

    /**
     * @param requestId 
     * @param actionType 
     * @param targetOp 
     * @return
     */
    public RequestStatus applyFallback(String requestId, String actionType, AuthorizedOperator targetOp) {
        // TODO implement here
        return null;
    }

    /**
     * @return
     */
    public Boolean allOpenCasesHandled() {
        // TODO implement here
        return null;
    }

    /**
     * @return
     */
    public Boolean closeShift() {
        // TODO implement here
        return null;
    }

}