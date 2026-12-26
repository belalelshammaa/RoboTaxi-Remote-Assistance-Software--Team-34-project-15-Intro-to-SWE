package ras.dataaccess;

import ras.domain.MapLocation;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class MapLocationDA {

    /**
     * Default constructor
     */
    public MapLocationDA() {
    }




    /**
     * @param locationId 
     * @return
     */
    public MapLocation findLocation(String locationId) {
        // Sample row. The SQL query replaces it later.
        MapLocation aLoc = new MapLocation();
        aLoc.setLocationId(locationId);
        aLoc.setCoordinates("30.0074, 31.4913");
        return aLoc;
    }

    /**
     * @param coordinates 
     * @return
     */
    public MapLocation findLocationByCoordinates(String coordinates) {
        // TODO implement here
        return null;
    }

    /**
     * @return
     */
    public List<MapLocation> findSafePoints() {
        // TODO implement here
        return null;
    }

}