package ras.domain;

import ras.view.CaseReviewForm;
import ras.dataaccess.InstructionDA;
import ras.dataaccess.VideoEvidenceDA;
import ras.dataaccess.DangerousStopCaseDA;
import ras.dataaccess.ReviewFindingDA;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class DangerousStopReviewController {

    /**
     * Default constructor
     */
    public DangerousStopReviewController() {
    }



    /**
     * 
     */
    private CaseReviewForm caseReviewForm;

    /**
     * 
     */
    private InstructionDA instructionDA;

    /**
     * 
     */
    private VideoEvidenceDA videoEvidenceDA;

    /**
     * 
     */
    private DangerousStopCaseDA dangerousStopCaseDA;

    /**
     * 
     */
    private ReviewFindingDA reviewFindingDA;

    /**
     * @return
     */
    public List<DangerousStopCase> requestDangerousStopList() {
        // TODO implement here
        return null;
    }

    /**
     * @param caseId 
     * @return
     */
    public DangerousStopCase openCase(String caseId) {
        // TODO implement here
        return null;
    }

    /**
     * @param caseId 
     * @return
     */
    public List<VideoEvidence> requestEvidence(String caseId) {
        // TODO implement here
        return null;
    }

    /**
     * @param caseId 
     * @param findings 
     * @param riskLevel
     */
    public void submitReviewFindings(String caseId, String findings, RiskLevel riskLevel) {
        // TODO implement here
    }

}