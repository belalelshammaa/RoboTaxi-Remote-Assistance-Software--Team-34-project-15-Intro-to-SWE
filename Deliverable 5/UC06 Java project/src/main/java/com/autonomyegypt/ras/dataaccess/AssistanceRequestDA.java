package com.autonomyegypt.ras.dataaccess;

import com.autonomyegypt.ras.domain.AssistanceRequest;
import com.autonomyegypt.ras.domain.AuthorizedOperator;
import com.autonomyegypt.ras.domain.PriorityLevel;
import com.autonomyegypt.ras.domain.ProblemType;
import com.autonomyegypt.ras.domain.RequestStatus;
import com.autonomyegypt.ras.domain.Trip;
import com.autonomyegypt.ras.domain.Vehicle;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AssistanceRequestDA extends BaseDA {
    private final VehicleDA vehicleDA;
    private final TripDA tripDA;
    private final AuthorizedOperatorDA operatorDA;
    private final InstructionDA instructionDA;
    private final RecordingDA recordingDA;

    public AssistanceRequestDA(DatabaseConnection database) {
        super(database);
        this.vehicleDA = new VehicleDA(database);
        this.tripDA = new TripDA(database);
        this.operatorDA = new AuthorizedOperatorDA(database);
        this.instructionDA = new InstructionDA(database);
        this.recordingDA = new RecordingDA(database);
    }

    public List<AssistanceRequest> findOpenRequestsByPriority() {
        List<AssistanceRequest> requests = new ArrayList<>();
        String sql = "SELECT requestId, vehicleId, tripId, operatorId, problemType, priorityLevel, "
                + "confidenceScore, raisedAt, assignedAt, resolvedAt, status, isDangerousStop, "
                + "videoDelayMs, pathDrawingBlocked, resolutionNotes "
                + "FROM AssistanceRequest WHERE status <> 'RESOLVED' "
                + "ORDER BY CASE priorityLevel "
                + "WHEN 'P1_DANGEROUS' THEN 1 "
                + "WHEN 'P2_SAFETY' THEN 2 "
                + "WHEN 'P3_BLOCKED' THEN 3 "
                + "WHEN 'P4_COMFORT' THEN 4 "
                + "ELSE 5 END ASC, raisedAt ASC";
        try (PreparedStatement ps = database.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                requests.add(mapRequest(rs));
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Failed querying open assistance requests.", ex);
        }
        return requests;
    }

    public AssistanceRequest findRequest(String requestId) {
        if (requestId == null || requestId.isBlank()) {
            return null;
        }
        String sql = "SELECT requestId, vehicleId, tripId, operatorId, problemType, priorityLevel, "
                + "confidenceScore, raisedAt, assignedAt, resolvedAt, status, isDangerousStop, "
                + "videoDelayMs, pathDrawingBlocked, resolutionNotes "
                + "FROM AssistanceRequest WHERE requestId = ?";
        try (PreparedStatement ps = database.getConnection().prepareStatement(sql)) {
            bind(ps, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return mapRequest(rs);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Failed reading AssistanceRequest " + requestId, ex);
        }
    }

    public void updateRequest(AssistanceRequest request) {
        String operatorId = request.getAssignedOperator() == null
                ? null
                : request.getAssignedOperator().getOperatorId();
        String sql = "UPDATE AssistanceRequest SET operatorId = ?, assignedAt = ?, resolvedAt = ?, "
                + "status = ?, videoDelayMs = ?, pathDrawingBlocked = ?, resolutionNotes = ? "
                + "WHERE requestId = ?";
        write(sql,
                operatorId,
                request.getAssignedAt(),
                request.getResolvedAt(),
                request.getStatus(),
                request.getVideoDelayMs(),
                request.isPathDrawingBlocked(),
                request.getResolutionNotes(),
                request.getRequestId());
    }

    private AssistanceRequest mapRequest(ResultSet rs) throws SQLException {
        String requestId = rs.getString("requestId");
        Vehicle vehicle = vehicleDA.findVehicle(rs.getString("vehicleId"));
        Trip trip = tripDA.findTrip(rs.getString("tripId"));
        AuthorizedOperator operator = operatorDA.findOperator(rs.getString("operatorId"));

        AssistanceRequest request = new AssistanceRequest(
                requestId,
                ProblemType.valueOf(rs.getString("problemType")),
                PriorityLevel.valueOf(rs.getString("priorityLevel")),
                rs.getDouble("confidenceScore"),
                parseDateTime(rs.getString("raisedAt")),
                parseDateTime(rs.getString("assignedAt")),
                parseDateTime(rs.getString("resolvedAt")),
                RequestStatus.valueOf(rs.getString("status")),
                rs.getInt("isDangerousStop") == 1,
                rs.getInt("videoDelayMs"),
                rs.getInt("pathDrawingBlocked") == 1,
                rs.getString("resolutionNotes"),
                vehicle,
                trip,
                operator
        );
        request.replaceInstructions(instructionDA.findByRequest(requestId));
        request.setRecording(recordingDA.findRecording(requestId));
        return request;
    }
}
