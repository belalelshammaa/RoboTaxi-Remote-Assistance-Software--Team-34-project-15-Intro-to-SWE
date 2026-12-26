package ras.domain;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class RemoteAssistant extends AuthorizedOperator {

    /**
     * Default constructor
     */
    public RemoteAssistant() {
    }

    /**
     * 
     */
    private AvailabilityStatus availabilityStatus = AvailabilityStatus.Available;

    /**
     * 
     */
    private Integer hourlyInterventionCount = 0;

    /**
     * 
     */
    private Integer continuousWorkMinutes = 0;

    /**
     * 
     */
    private List<Break> breaks;



    /**
     * @param aReq 
     * @return
     */
    public Boolean canAssist(AssistanceRequest aReq) {
        // TODO implement here
        return null;
    }

    /**
     * @param hourlyLimit 
     * @return
     */
    public Boolean isAvailable(Integer hourlyLimit) {
        // TODO implement here
        return null;
    }

    /**
     * @return
     */
    private Boolean isBreakDue() {
        // TODO implement here
        return null;
    }

    /**
     * @param status
     */
    public void setAvailabilityStatus(AvailabilityStatus status) {
        // TODO implement here
    }

    /**
     * @return
     */
    public Integer incrementHourlyInterventions() {
        // TODO implement here
        return null;
    }

    /**
     * 
     */
    public void releaseFromRequest() {
        // TODO implement here
    }

    /**
     * @param breaks 
     * @return
     */
    public Boolean isEligibleForHandover(List<Break> breaks) {
        // TODO implement here
        return null;
    }

}