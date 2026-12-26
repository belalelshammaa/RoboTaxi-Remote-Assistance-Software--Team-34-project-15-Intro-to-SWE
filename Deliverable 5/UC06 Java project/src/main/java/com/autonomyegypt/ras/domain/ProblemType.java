package com.autonomyegypt.ras.domain;

public enum ProblemType {
    DANGEROUS_STOP("Dangerous Stop"),
    PASSENGER_SAFETY("Passenger Safety"),
    BLOCKED_TRAFFIC("Blocked Traffic"),
    COMFORT("Comfort"),
    ROUTE_UNCERTAINTY("Route Uncertainty");

    private final String displayName;

    ProblemType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
