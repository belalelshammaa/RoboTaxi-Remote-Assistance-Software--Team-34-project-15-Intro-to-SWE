package ras.domain;

import java.util.List;

/** tripContext in the sequence diagram: what the window shows after the interruption is opened. */
public record TripContext(String tripId, String vehicleId, String passengerName, String passengerLanguage,
                          String accessibilityNeed, Double fareAmount, String reason,
                          List<SafeStop> safeStops, Boolean dangerousStop) {

    public Boolean hasAccessibilityNeed() {
        return accessibilityNeed != null && !accessibilityNeed.isBlank();
    }
}
