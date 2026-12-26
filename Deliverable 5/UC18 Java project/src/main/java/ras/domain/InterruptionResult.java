package ras.domain;

import java.time.LocalDateTime;

/** interruptionResult in the sequence diagram. Either the replacement fields or cxEscalationId are filled. */
public record InterruptionResult(String tripId, String refundId, Double cancelledFare, Double newFare,
                                 LocalDateTime endTime, String dropOffLocation, String replacementTripId,
                                 String replacementVehicleId, Integer etaMinutes, String cxEscalationId) {

    public Boolean hasReplacement() {
        return replacementVehicleId != null;
    }
}
