package com.autonomyegypt.ras.domain;

import java.time.LocalDateTime;

public class Instruction {
    private String instructionId;
    private final InstructionType instructionType;
    private final String pathData;
    private final LocalDateTime issuedAt;
    private final int videoDelayMs;

    public Instruction(InstructionType instructionType, String pathData, int videoDelayMs) {
        this(null, instructionType, pathData, LocalDateTime.now(), videoDelayMs);
    }

    public Instruction(String instructionId,
                       InstructionType instructionType,
                       String pathData,
                       LocalDateTime issuedAt,
                       int videoDelayMs) {
        this.instructionId = instructionId;
        this.instructionType = instructionType;
        this.pathData = pathData == null ? "" : pathData;
        this.issuedAt = issuedAt == null ? LocalDateTime.now() : issuedAt;
        this.videoDelayMs = videoDelayMs;
    }

    public String getInstructionId() {
        return instructionId;
    }

    public void setInstructionId(String instructionId) {
        this.instructionId = instructionId;
    }

    public InstructionType getInstructionType() {
        return instructionType;
    }

    public String getPathData() {
        return pathData;
    }

    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }

    public int getVideoDelayMs() {
        return videoDelayMs;
    }
}
