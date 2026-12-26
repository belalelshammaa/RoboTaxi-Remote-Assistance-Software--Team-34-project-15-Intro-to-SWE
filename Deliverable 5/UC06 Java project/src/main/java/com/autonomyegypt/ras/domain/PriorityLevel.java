package com.autonomyegypt.ras.domain;

public enum PriorityLevel {
    P1_DANGEROUS(1, "P1"),
    P2_SAFETY(2, "P2"),
    P3_BLOCKED(3, "P3"),
    P4_COMFORT(4, "P4");

    private final int rank;
    private final String shortLabel;

    PriorityLevel(int rank, String shortLabel) {
        this.rank = rank;
        this.shortLabel = shortLabel;
    }

    public int getRank() {
        return rank;
    }

    public String getShortLabel() {
        return shortLabel;
    }
}
