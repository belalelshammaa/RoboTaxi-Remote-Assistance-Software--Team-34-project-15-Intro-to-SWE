package com.autonomyegypt.ras.controller;

import com.autonomyegypt.ras.dataaccess.AssistanceRequestDA;
import com.autonomyegypt.ras.dataaccess.AuthorizedOperatorDA;
import com.autonomyegypt.ras.dataaccess.DatabaseConnection;
import com.autonomyegypt.ras.dataaccess.InstructionDA;
import com.autonomyegypt.ras.dataaccess.RecordingDA;
import com.autonomyegypt.ras.dataaccess.TripDA;
import com.autonomyegypt.ras.domain.AssistanceRequest;
import com.autonomyegypt.ras.domain.AuthorizedOperator;
import com.autonomyegypt.ras.domain.AvailabilityStatus;
import com.autonomyegypt.ras.domain.Instruction;
import com.autonomyegypt.ras.domain.InstructionResult;
import com.autonomyegypt.ras.domain.InstructionType;
import com.autonomyegypt.ras.domain.Recording;
import com.autonomyegypt.ras.domain.RemoteAssistant;
import com.autonomyegypt.ras.domain.ResolutionResult;
import com.autonomyegypt.ras.domain.Trip;
import com.autonomyegypt.ras.domain.WorkspaceData;
import com.autonomyegypt.ras.view.VehicleInterface;
import java.util.List;

/**
 * Application controller for UC06: Provide Vehicle Guidance.
 * Coordinates authorization, recording compliance, video latency lockout,
 * accessible drop-off verification, non-driving instruction dispatch, and atomic resolution.
 */
public class VehicleGuidanceHandler {
    private final DatabaseConnection database;
    private final AssistanceRequestDA requestDA;
    private final AuthorizedOperatorDA operatorDA;
    private final InstructionDA instructionDA;
    private final RecordingDA recordingDA;
    private final TripDA tripDA;
    private final VehicleInterface vehicleInterface;

    public VehicleGuidanceHandler(DatabaseConnection database, VehicleInterface vehicleInterface) {
        this.database = database;
        this.requestDA = new AssistanceRequestDA(database);
        this.operatorDA = new AuthorizedOperatorDA(database);
        this.instructionDA = new InstructionDA(database);
        this.recordingDA = new RecordingDA(database);
        this.tripDA = new TripDA(database);
        this.vehicleInterface = vehicleInterface == null ? new VehicleInterface() : vehicleInterface;
    }

    public static VehicleGuidanceHandler createDefault() {
        DatabaseConnection db = new DatabaseConnection(DatabaseConnection.DEFAULT_DB_PATH);
        db.seedDemoData();
        return new VehicleGuidanceHandler(db, new VehicleInterface());
    }

    public static VehicleGuidanceHandler createForDatabase(String dbPath) {
        DatabaseConnection db = new DatabaseConnection(dbPath);
        db.seedDemoData();
        return new VehicleGuidanceHandler(db, new VehicleInterface());
    }

    public List<AssistanceRequest> getPriorityQueue() {
        return requestDA.findOpenRequestsByPriority();
    }

    public AuthorizedOperator findOperator(String operatorId) {
        return operatorDA.findOperator(operatorId);
    }

    public AssistanceRequest findRequest(String requestId) {
        return requestDA.findRequest(requestId);
    }

    public WorkspaceData openAssistanceRequest(String requestId, String operatorId) {
        AssistanceRequest request = requireRequest(requestId);
        AuthorizedOperator operator = requireOperator(operatorId);

        if (!request.isAuthorized(operator)) {
            throw new SecurityException(
                    "Temporary authority revoked - request already claimed by another operator.");
        }

        boolean audioConsent = request.getTrip() != null && request.getTrip().hasAudioConsent();
        String streamUri = "rtsp://fleet.autonomyegypt.eg/"
                + request.getVehicle().getVehicleId().toLowerCase()
                + "/" + request.getRequestId().toLowerCase();

        database.inTransaction(() -> {
            if (request.getAssignedOperator() == null && operator instanceof RemoteAssistant) {
                RemoteAssistant assistant = (RemoteAssistant) operator;
                request.assignOperator(assistant);
                assistant.setAvailabilityStatus(AvailabilityStatus.BUSY);
                operatorDA.updateAssistant(assistant);
            }
            if (request.getRecording() == null || !request.getRecording().isRecordingActive()) {
                Recording rec = request.startRecording(streamUri, audioConsent);
                recordingDA.saveRecording(rec, request.getRequestId());
            }
            requestDA.updateRequest(request);
        });

        List<Instruction> instructions = instructionDA.findByRequest(requestId);
        request.replaceInstructions(instructions);

        String notice = audioConsent
                ? "Recording active: Video + Audio (passenger consent granted)."
                : "Recording active: Video-Only (no cabin audio consent).";
        return new WorkspaceData(request, operator, request.getRecording(), instructions, notice);
    }

    public boolean checkVideoDelay(String requestId, int videoDelayMs) {
        AssistanceRequest request = requireRequest(requestId);
        boolean blocked = request.updateVideoDelay(videoDelayMs);
        requestDA.updateRequest(request);
        return blocked;
    }

    public InstructionResult submitInstruction(String requestId,
                                               String operatorId,
                                               InstructionType instructionType,
                                               String pathData) {
        AssistanceRequest request = requireRequest(requestId);
        AuthorizedOperator operator = requireOperator(operatorId);

        if (!request.isAuthorized(operator)) {
            return InstructionResult.blockedAuth(
                    request.getVideoDelayMs(),
                    request.getStatus(),
                    "Temporary authority revoked - request already claimed by another operator.");
        }

        if (instructionType == InstructionType.DRAW_SHORT_PATH && !request.canDrawPath()) {
            return InstructionResult.blockedLatency(
                    request.getVideoDelayMs(),
                    request.getStatus(),
                    "Draw Short Path blocked: video delay is "
                            + request.getVideoDelayMs() + " ms (> 500 ms limit). "
                            + "Use Confirm Path, Wait / Hold, or End Trip.");
        }

        if (instructionType == InstructionType.END_TRIP
                && request.hasAccessibilityNeed()
                && (request.getTrip() == null || !request.getTrip().isAccessibleDropoffConfirmed())) {
            return InstructionResult.blockedAccessibility(
                    request.getVideoDelayMs(),
                    request.getStatus(),
                    "End Trip blocked: 3-point accessible drop-off verification is required "
                            + "for this passenger before ending the trip.");
        }

        final Instruction[] savedHolder = new Instruction[1];
        final boolean[] ackHolder = new boolean[1];

        database.inTransaction(() -> {
            Instruction instruction = request.recordInstruction(operator, instructionType, pathData);
            instructionDA.saveInstruction(instruction, requestId, operatorId);
            requestDA.updateRequest(request);
            if (instructionType == InstructionType.END_TRIP && request.getTrip() != null) {
                String reason = (pathData != null && !pathData.isBlank())
                        ? pathData
                        : request.getTrip().getDropoffLocation();
                request.getTrip().markInterrupted(reason);
                tripDA.updateTrip(request.getTrip());
            }
            ackHolder[0] = vehicleInterface.sendInstruction(
                    request.getVehicle().getVehicleId(), instructionType, pathData);
            savedHolder[0] = instruction;
        });

        String msg = "Instruction " + savedHolder[0].getInstructionId()
                + " (" + instructionType.getDisplayName() + ") sent to "
                + request.getVehicle().getVehicleId() + " and logged.";
        return InstructionResult.accepted(
                savedHolder[0],
                ackHolder[0],
                request.getVideoDelayMs(),
                request.getStatus(),
                msg);
    }

    public boolean confirmDropoffSuitability(String requestId,
                                             String dropoffLocation,
                                             boolean rampClear,
                                             boolean laneClear,
                                             boolean passengerInformed) {
        AssistanceRequest request = requireRequest(requestId);
        Trip trip = request.getTrip();
        if (trip == null) {
            return false;
        }
        if (trip.hasAccessibilityNeed()) {
            if (!(rampClear && laneClear && passengerInformed)) {
                return false;
            }
        } else {
            if (!(laneClear && passengerInformed)) {
                return false;
            }
        }
        trip.confirmAccessibleDropoff(dropoffLocation);
        tripDA.updateTrip(trip);
        return true;
    }

    public ResolutionResult resolveRequest(String requestId, String operatorId, String notes) {
        AssistanceRequest request = requireRequest(requestId);
        AuthorizedOperator operator = requireOperator(operatorId);

        if (!request.isAuthorized(operator)) {
            throw new SecurityException(
                    "Temporary authority revoked - operator cannot resolve this request.");
        }

        final int[] countHolder = new int[1];
        final String[] recIdHolder = new String[1];
        final boolean[] recStoppedHolder = new boolean[1];

        database.inTransaction(() -> {
            request.resolve(notes);
            requestDA.updateRequest(request);

            Recording recording = request.getRecording();
            if (recording != null) {
                recording.stopRecording();
                recordingDA.updateRecording(recording);
                recIdHolder[0] = recording.getRecordingId();
                recStoppedHolder[0] = !recording.isRecordingActive();
            }

            if (operator instanceof RemoteAssistant) {
                RemoteAssistant assistant = (RemoteAssistant) operator;
                assistant.incrementHourlyInterventions();
                assistant.releaseFromRequest();
                operatorDA.updateAssistant(assistant);
                countHolder[0] = assistant.getHourlyInterventionCount();
            }
        });

        String msg = "Request " + requestId + " resolved. Recording "
                + (recIdHolder[0] == null ? "none" : recIdHolder[0] + " stopped")
                + ". Hourly interventions: " + countHolder[0] + ".";
        return new ResolutionResult(
                true,
                requestId,
                request.getStatus(),
                recIdHolder[0],
                recStoppedHolder[0],
                operatorId,
                countHolder[0],
                msg);
    }

    public void closeDatabase() {
        database.close();
    }

    public VehicleInterface getVehicleInterface() {
        return vehicleInterface;
    }

    private AssistanceRequest requireRequest(String requestId) {
        AssistanceRequest request = requestDA.findRequest(requestId);
        if (request == null) {
            throw new IllegalArgumentException("Assistance request not found: " + requestId);
        }
        return request;
    }

    private AuthorizedOperator requireOperator(String operatorId) {
        AuthorizedOperator operator = operatorDA.findOperator(operatorId);
        if (operator == null) {
            throw new IllegalArgumentException("Authorized operator not found: " + operatorId);
        }
        return operator;
    }
}
