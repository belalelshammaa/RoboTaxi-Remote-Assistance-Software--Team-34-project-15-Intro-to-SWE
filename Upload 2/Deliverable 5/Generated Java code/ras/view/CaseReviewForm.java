package ras.view;

import ras.domain.DangerousStopReviewController;
import ras.domain.DangerousStopCase;
import ras.domain.Instruction;
import ras.domain.VideoEvidence;
import ras.domain.RiskLevel;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class CaseReviewForm {

    /**
     * Default constructor
     */
    public CaseReviewForm() {
    }

    /**
     * 
     */
    private DangerousStopReviewController dangerousStopReviewController;


    /**
     * @param aCase 
     * @param instructions
     */
    public void showCaseDetails(DangerousStopCase aCase, List<Instruction> instructions) {
        // TODO implement here
    }

    /**
     * @param clips
     */
    public void showEvidence(List<VideoEvidence> clips) {
        // TODO implement here
    }

    /**
     * @param findings 
     * @param riskLevel
     */
    public void submitFindings(String findings, RiskLevel riskLevel) {
        // TODO implement here
    }

}