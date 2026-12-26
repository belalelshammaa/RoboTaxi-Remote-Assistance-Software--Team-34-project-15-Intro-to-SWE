package ras.domain;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class Passenger {

    /**
     * Default constructor
     */
    public Passenger() {
    }

    /**
     * 
     */
    private String passengerId;

    /**
     * 
     */
    private String fullName;

    /**
     * 
     */
    private String phone;

    /**
     * 
     */
    private String preferredLanguage = "Arabic";

    /**
     * 
     */
    private String accessibilityNeeds;


    /**
     * @return
     */
    public String getPreferredLanguage() {
        // TODO implement here
        return "";
    }

    /**
     * @return
     */
    public String getAccessibilityNeeds() {
        // TODO implement here
        return "";
    }

    /**
     * @return
     */
    public Boolean hasAccessibilityNeed() {
        // TODO implement here
        return null;
    }

    /**
     * @return
     */
    public String getAccessibilitySummary() {
        // TODO implement here
        return "";
    }

}