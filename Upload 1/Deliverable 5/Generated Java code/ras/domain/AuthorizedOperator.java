package ras.domain;

import java.io.*;
import java.util.*;

/**
 * 
 */
public abstract class AuthorizedOperator {

    /**
     * Default constructor
     */
    public AuthorizedOperator() {
    }

    /**
     * 
     */
    private String operatorId;

    /**
     * 
     */
    private String fullName;

    /**
     * 
     */
    private String email;

    /**
     * 
     */
    private OperatorStatus status = OperatorStatus.Active;



    /**
     * Abstract in the design. StarUML writes a wrong subclass method for abstract operations, so add the word abstract by hand.
     * @param aReq 
     * @return
     */
    public Boolean canAssist(AssistanceRequest aReq) {
        // TODO implement here
        return null;
    }

    /**
     * @return
     */
    public Boolean isAvailable() {
        // TODO implement here
        return null;
    }

}