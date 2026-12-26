package ras.domain;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class Instruction {

    /**
     * Default constructor
     */
    public Instruction() {
    }

    /**
     * 
     */
    private String instructionId;

    /**
     * 
     */
    private InstructionType instructionType;

    /**
     * 
     */
    private String pathData;

    /**
     * 
     */
    private java.time.LocalDateTime issuedAt;

    /**
     * 
     */
    private Integer videoDelayMs;


    /**
     * @param instructionType 
     * @param pathData 
     * @param videoDelayMs
     */
    public Instruction(InstructionType instructionType, String pathData, Integer videoDelayMs) {
        // TODO implement here
    }

    /**
     * @return
     */
    public java.time.LocalDateTime getIssuedAt() {
        // TODO implement here
        return null;
    }

}