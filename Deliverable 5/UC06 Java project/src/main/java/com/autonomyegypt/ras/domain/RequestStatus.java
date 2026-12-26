package com.autonomyegypt.ras.domain;

public enum RequestStatus {
    PENDING("Pending"),
    ASSIGNED("Assigned"),
    GUIDANCE_ACTIVE("Guidance Active"),
    SAFE_STOP("Safe Stop"),
    RESOLVED("Resolved");

    private final String displayName;

    RequestStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
