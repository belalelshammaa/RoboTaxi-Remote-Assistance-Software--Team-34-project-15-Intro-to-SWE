package com.autonomyegypt.ras.domain;

public enum InstructionType {
    CONFIRM_PATH("Confirm Path"),
    DRAW_SHORT_PATH("Draw Short Path"),
    WAIT("Wait / Hold"),
    END_TRIP("End Trip");

    private final String displayName;

    InstructionType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
