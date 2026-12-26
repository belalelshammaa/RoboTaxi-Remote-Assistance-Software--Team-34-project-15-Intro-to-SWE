package ras.dataaccess;

import ras.domain.AssistanceRequest;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class AssistanceRequestDA {

    /**
     * Default constructor
     */
    public AssistanceRequestDA() {
    }












    /**
     * 
     */
    private TripDA tripDA;

    /**
     * 
     */
    private MapLocationDA mapLocationDA = new MapLocationDA();

    /**
     * 
     */
    private VehicleDA vehicleDA;

    /**
     * @param requestId 
     * @return
     */
    public AssistanceRequest findRequest(String requestId) {
        // TODO implement here
        return null;
    }

    /**
     * @param reportingMonth 
     * @return
     */
    public List<AssistanceRequest> findRequests(String reportingMonth) {
        // TODO implement here
        return null;
    }

    /**
     * @param seconds 
     * @return
     */
    public List<AssistanceRequest> findWaitingRequests(Integer seconds) {
        List<AssistanceRequest> waiting = new ArrayList<>();
        for (AssistanceRequest aReq : sampleRows()) {
            if (aReq.isUnassigned() && aReq.getWaitingSeconds(java.time.LocalDateTime.now()) > seconds) waiting.add(aReq);
        }
        return waiting;
    }

    /**
     * @return
     */
    public List<AssistanceRequest> findOpenRequestsByPriority() {
        // TODO implement here
        return null;
    }

    /**
     * @param shiftId 
     * @return
     */
    public List<AssistanceRequest> findOpenRequests(String shiftId) {
        // TODO implement here
        return null;
    }

    /**
     * @param aReq
     */
    public void saveRequest(AssistanceRequest aReq) {
        // TODO implement here
    }

    /**
     * @param aReq
     */
    public void updateRequest(AssistanceRequest aReq) {
        // TODO implement here
    }

    /** Sample rows for the walking skeleton. The SQL query replaces them later. */
    private List<AssistanceRequest> sampleRows() {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        return List.of(sampleRow("REQ-1", now.minusSeconds(35), null),
                sampleRow("REQ-2", now.minusSeconds(5), null),
                sampleRow("REQ-3", now.minusSeconds(60), now.minusSeconds(50)));
    }

    private AssistanceRequest sampleRow(String requestId, java.time.LocalDateTime raisedAt, java.time.LocalDateTime assignedAt) {
        AssistanceRequest aReq = new AssistanceRequest();
        aReq.setRequestId(requestId);
        aReq.setRaisedAt(raisedAt);
        aReq.setAssignedAt(assignedAt);
        aReq.setLocation(mapLocationDA.findLocation("LOC-1"));
        return aReq;
    }
}
