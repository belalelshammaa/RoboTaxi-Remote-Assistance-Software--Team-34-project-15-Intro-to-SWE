package ras.domain;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class MapLocation {

    /**
     * Default constructor
     */
    public MapLocation() {
    }

    /**
     * 
     */
    private String locationId;

    /**
     * 
     */
    private String coordinates;

    /**
     * 
     */
    private Integer requestCountInWindow = 0;

    /**
     * 
     */
    private Boolean isFlaggedForMapping = false;

    /**
     * 
     */
    private java.time.LocalDateTime lastFlaggedAt;

    /**
     * 
     */
    private String locationName;

    /**
     * 
     */
    private Boolean isSafeStopPoint = false;

    /**
     * 
     */
    private Boolean isDangerousArea = false;


    /**
     * @return
     */
    public String getCoordinates() {
        // TODO implement here
        return "";
    }

    /**
     * @return
     */
    public Boolean isDangerousArea() {
        // TODO implement here
        return null;
    }

    /**
     * @param point 
     * @return
     */
    public Integer distanceTo(MapLocation point) {
        // TODO implement here
        return null;
    }

}