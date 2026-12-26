package com.autonomyegypt.ras.domain;

public class ShiftSupervisor extends AuthorizedOperator {
    private final String supervisionZone;
    private final int escalationLevel;

    public ShiftSupervisor(String operatorId,
                           String fullName,
                           String email,
                           OperatorStatus status,
                           String supervisionZone,
                           int escalationLevel) {
        super(operatorId, fullName, email, status);
        this.supervisionZone = supervisionZone;
        this.escalationLevel = escalationLevel;
    }

    @Override
    public boolean canAssist(AssistanceRequest request) {
        if (request == null || getStatus() != OperatorStatus.ACTIVE) {
            return false;
        }
        // Assumption 1: ShiftSupervisor has temporary guidance authority only on
        // unassigned dangerous stops. Once claimed or non-dangerous, access is denied.
        return request.isDangerousStop() && request.getAssignedOperator() == null;
    }

    public String getSupervisionZone() {
        return supervisionZone;
    }

    public int getEscalationLevel() {
        return escalationLevel;
    }
}
