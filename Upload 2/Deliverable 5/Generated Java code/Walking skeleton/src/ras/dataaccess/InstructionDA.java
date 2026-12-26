package ras.dataaccess;

import ras.domain.Instruction;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class InstructionDA {

    /**
     * Default constructor
     */
    public InstructionDA() {
    }



    /**
     * @param instruction 
     * @param requestId 
     * @param operatorId 
     * @return
     */
    public String saveInstruction(Instruction instruction, String requestId, String operatorId) {
        // TODO implement here
        return "";
    }

    /**
     * @param requestId 
     * @return
     */
    public List<Instruction> findByRequest(String requestId) {
        // TODO implement here
        return null;
    }

}