package ras.domain;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class Refund {

    /**
     * Default constructor
     */
    public Refund() {
    }

    /**
     * 
     */
    private String refundId;

    /**
     * 
     */
    private Double amount;

    /**
     * 
     */
    private String reason;

    /**
     * 
     */
    private java.time.LocalDateTime issuedAt;

    /**
     * 
     */
    private RefundStatus status = RefundStatus.Issued;


    /**
     * @param amount 
     * @param reason
     */
    public Refund(Double amount, String reason) {
        // TODO implement here
    }

}