package com.autonomyegypt.ras.domain;

public abstract class AuthorizedOperator {
    private final String operatorId;
    private final String fullName;
    private final String email;
    private OperatorStatus status;

    protected AuthorizedOperator(String operatorId, String fullName, String email, OperatorStatus status) {
        this.operatorId = operatorId;
        this.fullName = fullName;
        this.email = email;
        this.status = status;
    }

    public abstract boolean canAssist(AssistanceRequest request);

    public String getOperatorId() {
        return operatorId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public OperatorStatus getStatus() {
        return status;
    }

    public void setStatus(OperatorStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return fullName + " (" + operatorId + ")";
    }
}
