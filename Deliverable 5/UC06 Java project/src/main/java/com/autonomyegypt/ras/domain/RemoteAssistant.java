package com.autonomyegypt.ras.domain;

public class RemoteAssistant extends AuthorizedOperator {
    private AvailabilityStatus availabilityStatus;
    private int hourlyInterventionCount;
    private int continuousWorkMinutes;

    public RemoteAssistant(String operatorId,
                           String fullName,
                           String email,
                           OperatorStatus status,
                           AvailabilityStatus availabilityStatus,
                           int hourlyInterventionCount,
                           int continuousWorkMinutes) {
        super(operatorId, fullName, email, status);
        this.availabilityStatus = availabilityStatus;
        this.hourlyInterventionCount = hourlyInterventionCount;
        this.continuousWorkMinutes = continuousWorkMinutes;
    }

    @Override
    public boolean canAssist(AssistanceRequest request) {
        if (request == null) {
            return false;
        }
        if (getStatus() == OperatorStatus.ON_BREAK
                || getStatus() == OperatorStatus.OFF_DUTY
                || availabilityStatus == AvailabilityStatus.ON_BREAK
                || availabilityStatus == AvailabilityStatus.OFFLINE) {
            return false;
        }
        AuthorizedOperator assigned = request.getAssignedOperator();
        return assigned == null || getOperatorId().equals(assigned.getOperatorId());
    }

    public int incrementHourlyInterventions() {
        this.hourlyInterventionCount += 1;
        return hourlyInterventionCount;
    }

    public void releaseFromRequest() {
        if (availabilityStatus == AvailabilityStatus.BUSY) {
            this.availabilityStatus = AvailabilityStatus.AVAILABLE;
        }
    }

    public AvailabilityStatus getAvailabilityStatus() {
        return availabilityStatus;
    }

    public void setAvailabilityStatus(AvailabilityStatus availabilityStatus) {
        this.availabilityStatus = availabilityStatus;
    }

    public int getHourlyInterventionCount() {
        return hourlyInterventionCount;
    }

    public int getContinuousWorkMinutes() {
        return continuousWorkMinutes;
    }

    public void setContinuousWorkMinutes(int continuousWorkMinutes) {
        this.continuousWorkMinutes = continuousWorkMinutes;
    }
}
