package com.autonomyegypt.ras.view;

import com.autonomyegypt.ras.domain.InstructionType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Simulated vehicle command adapter for non-driving guidance commands only.
 * No steering, throttle, or brake commands exist in this interface.
 */
public class VehicleInterface {
    private final List<String> dispatchLog = new ArrayList<>();

    public boolean sendInstruction(String vehicleId, InstructionType instructionType, String pathData) {
        if (vehicleId == null || vehicleId.isBlank() || instructionType == null) {
            return false;
        }
        String entry = vehicleId + " <- " + instructionType.name()
                + (pathData == null || pathData.isBlank() ? "" : " [" + pathData + "]");
        dispatchLog.add(entry);
        return true;
    }

    public List<String> getDispatchLog() {
        return Collections.unmodifiableList(dispatchLog);
    }
}
