package ras.view;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class SupervisorAlertWindow {

    /**
     * Default constructor
     */
    public SupervisorAlertWindow() {
    }


    /**
     * @param requestId 
     * @param location 
     * @param waitingSeconds
     */
    public void showAlert(String requestId, String location, Integer waitingSeconds) {
        // Text output for now.
        System.out.println("[view]   Request " + requestId + " at " + location + " is waiting for " + waitingSeconds + " seconds");
    }

}