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
    private MapLocationDA mapLocationDA;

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
        // TODO implement here
        return null;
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

}