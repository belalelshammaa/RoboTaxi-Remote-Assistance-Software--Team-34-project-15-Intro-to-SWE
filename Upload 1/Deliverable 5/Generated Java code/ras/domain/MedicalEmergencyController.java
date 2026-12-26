package ras.domain;

import ras.view.AssistantEmergencyForm;
import ras.view.EmergencyServicesGateway;
import ras.view.PassengerCabinScreen;
import ras.dataaccess.EmergencyCallDA;
import ras.dataaccess.PassengerDA;
import ras.dataaccess.MedicalEmergencyDA;
import ras.dataaccess.AssistanceRequestDA;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class MedicalEmergencyController {

    /**
     * Default constructor
     */
    public MedicalEmergencyController() {
    }



    /**
     * 
     */
    private AssistantEmergencyForm assistantEmergencyForm;

    /**
     * 
     */
    private EmergencyServicesGateway emergencyServicesGateway;

    /**
     * 
     */
    private PassengerCabinScreen passengerCabinScreen;

    /**
     * 
     */
    private EmergencyCallDA emergencyCallDA;

    /**
     * 
     */
    private PassengerDA passengerDA;

    /**
     * 
     */
    private MedicalEmergencyDA medicalEmergencyDA;

    /**
     * 
     */
    private AssistanceRequestDA assistanceRequestDA;

    /**
     * @param vehicleId 
     * @param tripId
     */
    public void requestMedicalHelp(String vehicleId, String tripId) {
        // TODO implement here
    }

    /**
     * @param requestId
     */
    public void reportMedicalEmergency(String requestId) {
        // TODO implement here
    }

    /**
     * @param requestId 
     * @return
     */
    public MedicalEmergency openCase(String requestId) {
        // TODO implement here
        return null;
    }

    /**
     * @param requestId 
     * @return
     */
    public Boolean connectToPassenger(String requestId) {
        // TODO implement here
        return null;
    }

    /**
     * @param requestId 
     * @param condition 
     * @return
     */
    public EmergencyCall contactEmergencyServices(String requestId, String condition) {
        // TODO implement here
        return null;
    }

    /**
     * @param requestId 
     * @param outcome
     */
    public void closeMedicalCase(String requestId, String outcome) {
        // TODO implement here
    }

}