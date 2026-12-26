package ras.domain;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class Vehicle {

    /**
     * Default constructor
     */
    public Vehicle() {
    }

    /**
     * 
     */
    private String vehicleId;

    /**
     * 
     */
    private String model;

    /**
     * 
     */
    private VehicleStatus status = VehicleStatus.Available;

    /**
     * 
     */
    private Double odometerKm;

    /**
     * 
     */
    private String currentCoordinates;

    /**
     * 
     */
    private Boolean isWheelchairAccessible = false;

    /**
     * 
     */
    private List<String> cameraFeeds;



    /**
     * @param accessibilityNeed 
     * @return
     */
    public Boolean isSuitableFor(Boolean accessibilityNeed) {
        // TODO implement here
        return null;
    }

    /**
     * @param locationCoords 
     * @return
     */
    public Integer calculateEta(String locationCoords) {
        // TODO implement here
        return null;
    }

    /**
     * 
     */
    public void dispatch() {
        // TODO implement here
    }

}