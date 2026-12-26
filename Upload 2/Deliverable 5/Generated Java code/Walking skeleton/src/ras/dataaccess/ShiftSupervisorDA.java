package ras.dataaccess;

import ras.domain.ShiftSupervisor;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class ShiftSupervisorDA extends AuthorizedOperatorDA {

    /**
     * Default constructor
     */
    public ShiftSupervisorDA() {
    }




    /**
     * @return
     */
    public ShiftSupervisor findSupervisorOnDuty() {
        // Sample row. The SQL query replaces it later.
        ShiftSupervisor aSup = new ShiftSupervisor();
        aSup.setOperatorId("SUP-1");
        aSup.setFullName("Sample Supervisor");
        return aSup;
    }

}