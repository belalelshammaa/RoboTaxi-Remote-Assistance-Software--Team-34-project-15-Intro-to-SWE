package ras.dataaccess;

import ras.domain.Trip;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class TripDA {

    /**
     * Default constructor
     */
    public TripDA() {
    }







    /**
     * 
     */
    private VehicleDA vehicleDA;

    /**
     * 
     */
    private PassengerDA passengerDA;

    /**
     * @param tripId 
     * @return
     */
    public Trip findTrip(String tripId) {
        // TODO implement here
        return null;
    }

    /**
     * @param vehicleId 
     * @return
     */
    public Trip findActiveTrip(String vehicleId) {
        // TODO implement here
        return null;
    }

    /**
     * @param reportingMonth 
     * @return
     */
    public List<Trip> findTrips(String reportingMonth) {
        // TODO implement here
        return null;
    }

    /**
     * @param aTrip 
     * @return
     */
    public String saveTrip(Trip aTrip) {
        // TODO implement here
        return "";
    }

    /**
     * @param aTrip
     */
    public void updateTrip(Trip aTrip) {
        // TODO implement here
    }

}