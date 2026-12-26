package ras.view;

import ras.domain.RequestStatus;
import ras.domain.TripUpdate;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class InCarDisplayWindow {

    /**
     * Default constructor
     */
    public InCarDisplayWindow() {
    }

    /**
     * 
     */
    private String vehicleId;





    /**
     * @param language 
     * @param status
     */
    public void showRequestStatus(String language, RequestStatus status) {
        // TODO implement here
    }

    /**
     * @param language 
     * @param hasAudio
     */
    public void showRecordingNotice(String language, Boolean hasAudio) {
        // TODO implement here
    }

    /**
     * @param language 
     * @param update 
     * @param details
     */
    public void showTripUpdate(String language, TripUpdate update, List<String> details) {
        // TODO implement here
    }

}